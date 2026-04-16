package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadEnrollmentResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmEnrollmentService;
import org.example.goalinproject.entity.CrmAutomationCampaign;
import org.example.goalinproject.entity.CrmAutomationEnrollment;
import org.example.goalinproject.entity.CrmAutomationNode;
import org.example.goalinproject.repository.CrmAutomationCampaignRepository;
import org.example.goalinproject.repository.CrmAutomationEnrollmentRepository;
import org.example.goalinproject.repository.CrmAutomationNodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrmEnrollmentServiceImpl implements CrmEnrollmentService {

    private final CrmAutomationEnrollmentRepository enrollmentRepository;
    private final CrmAutomationCampaignRepository campaignRepository;
    private final CrmAutomationNodeRepository nodeRepository;

    @Override
    @Transactional
    public String manualEnroll(Long campaignId, List<Long> leadIds) {
        CrmAutomationCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Chiến dịch"));

        if (!campaign.getIsActive()) {
            throw new RuntimeException("Chiến dịch đang bị Tắt, không thể ép khách chạy vào!");
        }

        if (campaign.getEntryNodeId() == null) {
            throw new RuntimeException("Chiến dịch chưa được cấu hình Sơ đồ (Entry Node null)!");
        }

        int successCount = 0;
        List<CrmAutomationEnrollment> newEnrollments = new ArrayList<>();

        for (Long leadId : leadIds) {
            // Kiểm tra xem khách đã đang chạy trong kịch bản này chưa (tránh spam)
            boolean isRunning = enrollmentRepository.existsByLeadIdAndCampaignIdAndStatus(leadId, campaignId, "WAITING");
            if (isRunning) continue; // Bỏ qua nếu đang chạy rồi

            CrmAutomationEnrollment enrollment = CrmAutomationEnrollment.builder()
                    .leadId(leadId)
                    .campaignId(campaignId)
                    .currentNodeId(campaign.getEntryNodeId())
                    .status("WAITING")
                    .executeAt(LocalDateTime.now()) // Cho chạy ngay lập tức với node đầu tiên
                    .build();

            newEnrollments.add(enrollment);
            successCount++;
        }

        if (!newEnrollments.isEmpty()) {
            enrollmentRepository.saveAll(newEnrollments);
        }

        return String.format("Đã đưa thành công %d/%d khách vào hàng đợi của chiến dịch: %s",
                successCount, leadIds.size(), campaign.getName());
    }

    @Override
    @Transactional
    public void cancelEnrollment(Long enrollmentId) {
        CrmAutomationEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tiến trình"));

        // Bạn có thể dùng enrollmentRepository.delete(enrollment); để xóa hẳn.
        // Nhưng best practice là cập nhật trạng thái để giữ lịch sử:
        enrollment.setStatus("CANCELLED");
        enrollmentRepository.save(enrollment);

        log.info("Đã hủy khẩn cấp tiến trình ID: {} của Lead: {}", enrollmentId, enrollment.getLeadId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeadEnrollmentResponse> getLeadEnrollments(Long leadId) {
        // 1. Lấy tất cả lịch sử tiến trình của khách này
        List<CrmAutomationEnrollment> enrollments = enrollmentRepository.findByLeadId(leadId);

        if (enrollments.isEmpty()) return new ArrayList<>();

        // 2. Lấy danh sách Campaign ID và Node ID
        List<Long> campaignIds = enrollments.stream().map(CrmAutomationEnrollment::getCampaignId).distinct().collect(Collectors.toList());
        List<Long> nodeIds = enrollments.stream().map(CrmAutomationEnrollment::getCurrentNodeId).distinct().collect(Collectors.toList());

        // 3. Query thẳng vào bảng Campaign và Node 1 lần duy nhất (Tránh N+1 Query)
        Map<Long, CrmAutomationCampaign> campaignMap = campaignRepository.findAllById(campaignIds).stream()
                .collect(Collectors.toMap(CrmAutomationCampaign::getId, Function.identity()));

        Map<Long, CrmAutomationNode> nodeMap = nodeRepository.findAllById(nodeIds).stream()
                .collect(Collectors.toMap(CrmAutomationNode::getId, Function.identity()));

        // 4. Ghép data lại để trả về
        return enrollments.stream().map(en -> {
            String campaignName = campaignMap.containsKey(en.getCampaignId()) ? campaignMap.get(en.getCampaignId()).getName() : "Không xác định";
            String nodeName = nodeMap.containsKey(en.getCurrentNodeId()) ? nodeMap.get(en.getCurrentNodeId()).getName() : "Hoàn thành/Mất dấu";

            return LeadEnrollmentResponse.builder()
                    .enrollmentId(en.getId())
                    .campaignId(en.getCampaignId())
                    .campaignName(campaignName)
                    .currentNodeId(en.getCurrentNodeId())
                    .nodeName(nodeName)
                    .status(en.getStatus())
                    .executeAt(en.getExecuteAt())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void retryEnrollment(Long enrollmentId) {
        CrmAutomationEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tiến trình automation"));

        if (!"FAILED".equals(enrollment.getStatus())) {
            throw new RuntimeException("Chỉ có thể chạy lại các tiến trình đang ở trạng thái lỗi (FAILED)");
        }

        // Reset trạng thái để Cronjob hốt đi chạy lại ngay lập tức
        enrollment.setStatus("WAITING");
        enrollment.setExecuteAt(LocalDateTime.now());

        enrollmentRepository.save(enrollment);
        log.info("🛠️ Đã reset và lên lịch chạy lại cho Enrollment ID: {}", enrollmentId);
    }

    @Override
    @Transactional
    public int retryAllFailedInCampaign(Long campaignId) {
        // Kiểm tra xem chiến dịch có tồn tại không
        if (!campaignRepository.existsById(campaignId)) {
            throw new RuntimeException("Không tìm thấy chiến dịch ID: " + campaignId);
        }

        // Chạy Bulk Update để reset tất cả khách hàng bị lỗi trong chiến dịch này
        int updatedCount = enrollmentRepository.retryAllFailedInCampaign(campaignId, LocalDateTime.now());

        log.info("🚑 Đã kích hoạt cứu hộ hàng loạt cho {} khách hàng trong Campaign ID: {}", updatedCount, campaignId);
        return updatedCount;
    }
}