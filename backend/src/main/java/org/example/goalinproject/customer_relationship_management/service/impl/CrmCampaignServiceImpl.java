package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.customer_relationship_management.dto.request.CrmCampaignSaveRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CampaignChartDto;
import org.example.goalinproject.customer_relationship_management.enums.TriggerType;
import org.example.goalinproject.customer_relationship_management.service.CrmCampaignService;
import org.example.goalinproject.entity.CrmAutomationCampaign;
import org.example.goalinproject.entity.CrmAutomationEnrollment;
import org.example.goalinproject.entity.CrmAutomationNode;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrmCampaignServiceImpl implements CrmCampaignService {

    private final CrmAutomationCampaignRepository campaignRepository;
    private final CrmAutomationNodeRepository nodeRepository;
    private final CrmMarketingInteractionRepository interactionRepository;
    private final CrmAutomationEnrollmentRepository enrollmentRepository;
    private final CrmLeadRepository leadRepository;

    @Override
    public List<Map<String, Object>> getAllCampaigns() {
        // 1. Lấy danh sách Campaign như bình thường
        List<CrmAutomationCampaign> campaigns = campaignRepository.findAllByOrderByIdDesc();

        // 2. Lấy thống kê thực tế từ Database (Chỉ tốn đúng 1 query SQL)
        List<Object[]> statsList = campaignRepository.getCampaignsWithQuickStats();
        Map<Long, Map<String, Number>> statsMap = new HashMap<>();

        // 3. Tính toán tỷ lệ % và nhét vào Map để tra cứu cho nhanh (O(1))
        for (Object[] row : statsList) {
            Long campId = ((Number) row[0]).longValue();
            long enrolledCount = ((Number) row[1]).longValue();
            long deliveredCount = ((Number) row[2]).longValue();
            long openCount = ((Number) row[3]).longValue();
            long clickCount = ((Number) row[4]).longValue();

            // Tính toán tỷ lệ (Tránh lỗi ArithmeticException chia cho 0)
            long openRate = deliveredCount > 0 ? Math.round(((double) openCount / deliveredCount) * 100) : 0;
            // Tỷ lệ Click (CTR) thường tính dựa trên số người Đã mở Email
            long clickRate = openCount > 0 ? Math.round(((double) clickCount / openCount) * 100) : 0;

            statsMap.put(campId, Map.of(
                    "enrolledCount", enrolledCount,
                    "openRate", openRate,
                    "clickRate", clickRate
            ));
        }

        // 4. Ghép dữ liệu Thống kê vào thông tin Campaign trả về cho Frontend
        return campaigns.stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("name", c.getName());
            map.put("description", c.getDescription());
            map.put("isActive", c.getIsActive());
            map.put("triggerType", c.getTriggerType());
            map.put("createdAt", c.getCreatedAt());

            // Lấy thông số thực tế từ Map, nếu Campaign mới tạo chưa có data thì mặc định là 0
            Map<String, Number> stats = statsMap.getOrDefault(c.getId(), Map.of("enrolledCount", 0, "openRate", 0, "clickRate", 0));
            map.put("enrolledCount", stats.get("enrolledCount"));
            map.put("openRate", stats.get("openRate"));
            map.put("clickRate", stats.get("clickRate"));

            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getCampaignDetail(Long id) {
        CrmAutomationCampaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Campaign"));

        List<CrmAutomationNode> nodes = nodeRepository.findByCampaignId(id);

        Map<String, Object> response = new HashMap<>();
        response.put("campaign", campaign);
        response.put("nodes", nodes); // Frontend sẽ nhận cục này để tự nối lại sơ đồ
        return response;
    }

    @Override
    @Transactional
    public Map<String, Object> saveCampaign(CrmCampaignSaveRequest request) {

        // 🌟 1. LOGIC "TỰ NẢY SỐ" CHO HÀM TẠO MỚI (CHỐNG FRONTEND NGÁO)
        TriggerType inferredTriggerType;
        if (request.getTriggerCondition() != null && !request.getTriggerCondition().trim().isEmpty()) {
            inferredTriggerType = TriggerType.SEGMENT_JOINED;
        } else {
            inferredTriggerType = TriggerType.MANUAL;
        }

        // 2. Xử lý trạng thái bật/tắt an toàn
        boolean initialActiveState = request.getIsActive() != null ? request.getIsActive() : false;

        // BƯỚC 1: Lưu Campaign trước để lấy ID thực tế
        CrmAutomationCampaign campaign = CrmAutomationCampaign.builder()
                .name(request.getName())
                .description(request.getDescription())
                .triggerType(inferredTriggerType) // 🌟 Dùng cái đã nội suy ở trên
                .triggerCondition(request.getTriggerCondition())
                .exitSegmentId(request.getExitSegmentId())
                .isActive(initialActiveState) // 🌟 Gán đúng 1 lần thôi
                .build();

        campaign = campaignRepository.save(campaign);

        // Chạy hàm phụ trợ để xử lý đống Nodes
        processAndSaveNodes(campaign, request);

        return getCampaignDetail(campaign.getId());
    }

    @Override
    @Transactional
    public Map<String, Object> updateCampaign(Long id, CrmCampaignSaveRequest request) {
        CrmAutomationCampaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Campaign"));

        // 🌟 THÊM ĐOẠN NÀY ĐỂ BẢO VỆ HỆ THỐNG
        if (campaign.getIsActive()) {
            throw new RuntimeException("Chiến dịch đang HOẠT ĐỘNG! Vui lòng TẮT chiến dịch trước khi chỉnh sửa sơ đồ.");
        }

        // Cập nhật thông tin cơ bản
        campaign.setName(request.getName());
        campaign.setDescription(request.getDescription());
        campaign.setTriggerCondition(request.getTriggerCondition());
        campaign.setExitSegmentId(request.getExitSegmentId());

        // 🌟 LOGIC "TỰ NẢY SỐ" ĐỂ CHỐNG LỖI TỪ FRONTEND
        if (request.getTriggerCondition() != null && !request.getTriggerCondition().trim().isEmpty()) {
            // Nếu có truyền ID Phân khúc -> Ép thẳng thành SEGMENT_JOINED
            campaign.setTriggerType(TriggerType.SEGMENT_JOINED);
        } else {
            // Nếu trống -> Ép về MANUAL (Hoặc lấy theo Frontend gửi tùy ý)
            campaign.setTriggerType(TriggerType.MANUAL);
        }

        if (request.getIsActive() != null) {
            campaign.setIsActive(request.getIsActive());
        }

        // Xóa sạch Nodes cũ của Campaign này đi (Vì sơ đồ đã thay đổi, update từng cái cực kỳ phức tạp)
        nodeRepository.deleteByCampaignId(id);

        // Chạy lại hàm xử lý đống Nodes mới
        processAndSaveNodes(campaign, request);

        return getCampaignDetail(campaign.getId());
    }

    @Override
    @Transactional
    public Map<String, Object> toggleCampaign(Long id, Boolean isActive) {
        CrmAutomationCampaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Campaign"));
        campaign.setIsActive(isActive);
        campaignRepository.save(campaign);
        return Map.of("message", isActive ? "Đã bật chiến dịch" : "Đã tắt chiến dịch", "isActive", isActive);
    }

    @Override
    public Map<String, Object> getCampaignPerformance(Long id) {
        // 1. Kiểm tra xem chiến dịch có tồn tại không
        if (!campaignRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy chiến dịch ID: " + id);
        }

        // 2. Gọi Repository để đếm số liệu thực tế cực nhanh
        long totalEnrolled = enrollmentRepository.countByCampaignId(id);
        long currentlyWaiting = enrollmentRepository.countByCampaignIdAndStatus(id, "WAITING");
        long completed = enrollmentRepository.countByCampaignIdAndStatus(id, "COMPLETED");
        long failed = enrollmentRepository.countByCampaignIdAndStatus(id, "FAILED");

        // 3. Trả về Map chuẩn cho giao diện
        return Map.of(
                "campaignId", id,
                "totalEnrolled", totalEnrolled,
                "currentlyWaiting", currentlyWaiting,
                "completed", completed,
                "failed", failed
        );
    }

    // =========================================================================
    // HÀM PRIVATE XỬ LÝ LOGIC MAPPING ID CỦA NODE
    // =========================================================================
    private void processAndSaveNodes(CrmAutomationCampaign campaign, CrmCampaignSaveRequest request) {
        if (request.getNodes() == null || request.getNodes().isEmpty()) {
            return;
        }

        // BƯỚC 2: Chuyển DTO thành Entity và Lưu Lần 1 (Chưa có nextNodeId)
        List<CrmAutomationNode> nodesToSave = request.getNodes().stream().map(dto -> {
            CrmAutomationNode node = new CrmAutomationNode();
            node.setCampaignId(campaign.getId());
            node.setFrontendId(dto.getFrontendId()); // GIỮ LẠI ID GIẢ TỪ FRONTEND
            node.setName(dto.getName());
            node.setNodeType(dto.getNodeType());
            node.setConfigJson(dto.getConfigJson());
            return node;
        }).collect(Collectors.toList());

        // SaveAll Lần 1: Lúc này các node đã có `id` thực tế trong Database
        List<CrmAutomationNode> savedNodes = nodeRepository.saveAll(nodesToSave);

        // BƯỚC 3: Tạo "Từ điển" tra cứu (Map) giữa frontendId (Key) và id thực tế (Value)
        Map<String, Long> frontendIdToRealIdMap = new HashMap<>();
        for (CrmAutomationNode node : savedNodes) {
            frontendIdToRealIdMap.put(node.getFrontendId(), node.getId());
        }

        // BƯỚC 4: Duyệt lại mảng DTO ban đầu để móc nối nextNodeId dựa vào từ điển
        for (CrmCampaignSaveRequest.CampaignNodeDto dto : request.getNodes()) {
            // Tìm lại node thực tế tương ứng trong DB
            Long currentRealId = frontendIdToRealIdMap.get(dto.getFrontendId());
            CrmAutomationNode realNode = savedNodes.stream()
                    .filter(n -> n.getId().equals(currentRealId))
                    .findFirst().orElseThrow();

            // Cập nhật nextNodeId
            if (dto.getNextFrontendNodeId() != null) {
                realNode.setNextNodeId(frontendIdToRealIdMap.get(dto.getNextFrontendNodeId()));
            }
            // Cập nhật falseNextNodeId (nếu có)
            if (dto.getFalseNextFrontendNodeId() != null) {
                realNode.setFalseNextNodeId(frontendIdToRealIdMap.get(dto.getFalseNextFrontendNodeId()));
            }
        }

        // SaveAll Lần 2: Cập nhật lại các mối nối vào DB
        nodeRepository.saveAll(savedNodes);

        // BƯỚC 5: Móc nối Entry Node cho Campaign
        if (request.getEntryFrontendNodeId() != null) {
            Long entryRealId = frontendIdToRealIdMap.get(request.getEntryFrontendNodeId());
            campaign.setEntryNodeId(entryRealId);
            campaignRepository.save(campaign); // Lưu lại Campaign
        }
    }

    @Override
    @Transactional
    public Map<String, Object> cloneCampaign(Long originalCampaignId) {
        // 1. Lấy Campaign gốc
        CrmAutomationCampaign originalCampaign = campaignRepository.findById(originalCampaignId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Chiến dịch gốc"));

        // 2. Tạo Campaign mới (Nhân bản thông tin)
        // 2. Tạo Campaign mới (Nhân bản thông tin)
        CrmAutomationCampaign newCampaign = CrmAutomationCampaign.builder()
                .name(originalCampaign.getName() + " (Bản sao)")
                .description(originalCampaign.getDescription())
                .triggerType(originalCampaign.getTriggerType())
                .triggerCondition(originalCampaign.getTriggerCondition())
                .exitSegmentId(originalCampaign.getExitSegmentId()) // 🌟 NHÂN BẢN TRƯỜNG MỚI
                .isActive(false)
                .build();
        newCampaign = campaignRepository.save(newCampaign);

        // 3. Lấy toàn bộ Node của Campaign cũ
        List<CrmAutomationNode> oldNodes = nodeRepository.findByCampaignId(originalCampaignId);
        if (oldNodes.isEmpty()) {
            return getCampaignDetail(newCampaign.getId()); // Nếu không có Node thì trả về luôn
        }

        // 4. Tạo các Node mới và dùng Map để theo dõi (Old ID -> New Node)
        Map<Long, CrmAutomationNode> idMapping = new HashMap<>();
        List<CrmAutomationNode> newNodes = new ArrayList<>();

        for (CrmAutomationNode oldNode : oldNodes) {
            CrmAutomationNode newNode = new CrmAutomationNode();
            newNode.setCampaignId(newCampaign.getId());
            newNode.setNodeType(oldNode.getNodeType());
            // Copy chuỗi JSON sang
            newNode.setConfigJson(oldNode.getConfigJson());

            // Lưu lại để có ID mới
            newNode = nodeRepository.save(newNode);

            idMapping.put(oldNode.getId(), newNode);
            newNodes.add(newNode);
        }

        // 5. Quét lại các Node mới để cập nhật các mối nối (Next / False Next) sang bộ ID mới
        for (CrmAutomationNode oldNode : oldNodes) {
            CrmAutomationNode newNode = idMapping.get(oldNode.getId());

            if (oldNode.getNextNodeId() != null) {
                newNode.setNextNodeId(idMapping.get(oldNode.getNextNodeId()).getId());
            }
            if (oldNode.getFalseNextNodeId() != null) {
                newNode.setFalseNextNodeId(idMapping.get(oldNode.getFalseNextNodeId()).getId());
            }
            // Update lại DB
            nodeRepository.save(newNode);
        }

        // 6. Cập nhật lại Entry Node (Cổng vào) cho Campaign mới
        if (originalCampaign.getEntryNodeId() != null) {
            newCampaign.setEntryNodeId(idMapping.get(originalCampaign.getEntryNodeId()).getId());
            campaignRepository.save(newCampaign);
        }

        log.info("✅ Đã nhân bản thành công Campaign ID {} thành Campaign ID {}", originalCampaignId, newCampaign.getId());
        return getCampaignDetail(newCampaign.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CampaignChartDto> getCampaignAnalyticsChart(Long campaignId, LocalDate startDate, LocalDate endDate) {

        // Đặt giờ: Bắt đầu từ 00:00:00 của startDate đến 23:59:59 của endDate
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        List<Object[]> results = interactionRepository.getCampaignAnalyticsChart(campaignId, start, end);

        // Chuyển List<Object[]> của Native SQL sang List<DTO> cho đẹp
        return results.stream().map(row -> {
            return CampaignChartDto.builder()
                    .date(row[0].toString()) // CAST(interacted_at AS DATE) trả về Date, toString ra "YYYY-MM-DD"
                    .delivered(((Number) row[1]).intValue())
                    .opens(((Number) row[2]).intValue())
                    .clicks(((Number) row[3]).intValue())
                    .failed(((Number) row[4]).intValue())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void cancelEnrollment(Long campaignId, Long enrollmentId) {
        // Tìm tiến trình đang bị lỗi
        CrmAutomationEnrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy dữ liệu tiến trình này."));

        // Kiểm tra xem tiến trình này có đúng thuộc về Campaign hiện tại không
        if (!enrollment.getCampaignId().equals(campaignId)) {
            throw new RuntimeException("Tiến trình không thuộc về Kịch bản này.");
        }

        // Cách 1: Xóa hẳn khỏi Database (Hard Delete - Dọn dẹp sạch sẽ)
        enrollmentRepository.delete(enrollment);

        // Cách 2: (Khuyên dùng) Đổi trạng thái thành CANCELLED để lưu lịch sử
        // enrollment.setStatus("CANCELLED");
        // enrollment.setErrorMessage("Đã bị Admin ép dừng thủ công");
        // enrollmentRepository.save(enrollment);

        log.info("🛑 Đã rút thủ công Enrollment ID {} khỏi Campaign ID {}", enrollmentId, campaignId);
    }

    @Override
    public List<Map<String, Object>> getFailedEnrollments(Long campaignId) {
        // 1. Lấy toàn bộ các tiến trình đang bị lỗi (FAILED) của chiến dịch này
        List<CrmAutomationEnrollment> failedList = enrollmentRepository.findByCampaignIdAndStatus(campaignId, "FAILED");

        if (failedList.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. Gom nhóm ID Khách hàng để query tên thật
        List<Long> leadIds = failedList.stream()
                .map(CrmAutomationEnrollment::getLeadId)
                .distinct()
                .collect(Collectors.toList());

        // 3. Fetch Tên Khách hàng từ Database (Sử dụng CrmLeadRepository)
        Map<Long, String> leadNameMap = leadRepository.findAllById(leadIds).stream()
                .collect(Collectors.toMap(
                        lead -> lead.getId(),
                        lead -> lead.getFullName() != null ? lead.getFullName() : "Khách không có tên"
                ));

        // 4. Map dữ liệu thật ra chuẩn mà Frontend (Vue) đang cần
        return failedList.stream().map(enrollment -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", enrollment.getId()); // Đây là enrollmentId dùng để gọi API rút khách/retry
            map.put("leadName", leadNameMap.getOrDefault(enrollment.getLeadId(), "Khách hàng #" + enrollment.getLeadId()));

            // Lấy nguyên nhân lỗi, nếu trống thì để mặc định
            String errorMsg = enrollment.getErrorMessage();
            map.put("errorMessage", (errorMsg != null && !errorMsg.isEmpty()) ? errorMsg : "Lỗi hệ thống/Hết thời gian chờ (Timeout)");

            // Dùng thời gian updatedAt (Lúc bị chuyển status thành FAILED) làm thời điểm lỗi
            map.put("failedAt", enrollment.getUpdatedAt());

            return map;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteCampaign(Long id) {
        CrmAutomationCampaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Chiến dịch này."));

        // 1. Xóa toàn bộ các Node (Sơ đồ) thuộc về chiến dịch này
        nodeRepository.deleteByCampaignId(id);

        // 2. Tùy chọn: Xóa các tiến trình đang chạy dở (Enrollments)
        enrollmentRepository.deleteByCampaignId(id);

        // 3. Xóa Chiến dịch
        campaignRepository.delete(campaign);
        log.info("🗑️ Đã xóa thành công Campaign ID: {}", id);
    }
}
