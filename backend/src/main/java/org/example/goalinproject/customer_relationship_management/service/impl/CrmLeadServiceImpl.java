package org.example.goalinproject.customer_relationship_management.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadPoolService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadService;
import org.example.goalinproject.customer_relationship_management.enums.LeadStage;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmLeadServiceImpl implements CrmLeadService {

    private final CrmLeadRepository crmLeadRepository;
    private final CrmActivityRepository crmActivityRepository;
    private final CrmLeadTagRepository crmLeadTagRepository;
    private final CrmStageRepository crmStageRepository;
    private final ObjectMapper objectMapper;
    private final StudentProfileRepository studentProfileRepository;
    private final SystemConfigRepository systemConfigRepository;
    private final CrmLeadSourceRepository crmLeadSourceRepository;
    // 🌟 THÊM REPO NÀY ĐỂ TRA CỨU MÃ THANH TOÁN
    private final PaymentTransactionRepository paymentTransactionRepository;
    @Lazy
    private final CrmLeadPoolService crmLeadPoolService;
    private final CrmTagRepository crmTagRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListResponse> searchLeads(LeadSearchRequest request, Pageable pageable) {
        return crmLeadRepository.searchLeadsDynamic(request, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public LeadDetailResponse getLeadDetail(Long id) {
        CrmLead lead = crmLeadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng tiềm năng"));

        String leadName = "Khách vãng lai";
        String leadPhone = "Chưa cập nhật";

        if (lead.getStudentId() != null) {
            var profileOpt = studentProfileRepository.findByUserId(lead.getStudentId());
            if (profileOpt.isPresent()) {
                leadName = profileOpt.get().getFullName();
                leadPhone = profileOpt.get().getPhone();
            }
        } else if (lead.getCustomData() != null) {
            Map<String, Object> data = lead.getCustomData();
            if (data.get("raw_name") != null) leadName = data.get("raw_name").toString();
            if (data.get("raw_phone") != null) leadPhone = data.get("raw_phone").toString();
        }

        List<Long> tagIds = crmLeadTagRepository.findByLeadId(id).stream()
                .map(CrmLeadTag::getTagId)
                .collect(Collectors.toList());

        List<LeadDetailResponse.TagInfoDto> tagInfos = new java.util.ArrayList<>();

        if (!tagIds.isEmpty()) {
            // Lấy thẳng từ bảng Tags lên (Bao gồm cả những Tag đã bị Sếp tắt)
            tagInfos = crmTagRepository.findAllById(tagIds).stream()
                    .map(t -> LeadDetailResponse.TagInfoDto.builder()
                            .id(t.getId())
                            .name(t.getName())
                            .color(t.getColor())
                            .build())
                    .collect(Collectors.toList());
        }

        return LeadDetailResponse.builder()
                .id(lead.getId())
                .studentId(lead.getStudentId())
                .studentName(leadName)
                .phone(leadPhone)
                .stageId(lead.getStageId())
                .expectedRevenue(lead.getExpectedRevenue())
                .expectedClosingDate(lead.getExpectedClosingDate())
                .assignedTo(lead.getAssignedTo())
                .tags(tagInfos)
                .build();
    }

    @Override
    @Transactional
    public Long createLead(LeadCreateRequest request) {
        CrmStage firstStage = crmStageRepository.findByPipelineIdOrderByOrderIndexAsc(request.getPipelineId())
                .stream().findFirst()
                .orElseThrow(() -> new RuntimeException("Pipeline chưa cấu hình Stage."));

        if (request.getUtmSource() != null && !request.getUtmSource().isEmpty()) {
            crmLeadSourceRepository.findByCode(request.getUtmSource())
                    .orElseThrow(() -> new RuntimeException("Nguồn khách hàng (UTM Source) không hợp lệ. Vui lòng chọn từ danh sách."));
        }

        Map<String, Object> rawDataMap = null;
        if (request.getStudentId() == null) {
            rawDataMap = new HashMap<>();
            rawDataMap.put("raw_name", request.getRawName() != null ? request.getRawName() : "Khách chưa rõ tên");
            rawDataMap.put("raw_phone", request.getRawPhone() != null ? request.getRawPhone() : "Chưa có SĐT");
        }

        CrmLead lead = CrmLead.builder()
                .studentId(request.getStudentId())
                .serviceId(request.getServiceId())
                .utmSource(request.getUtmSource())
                .lastInteractionAt(LocalDateTime.now())
                .pipelineId(request.getPipelineId())
                .stageId(firstStage.getId())
                .customData(rawDataMap)
                .build();

        // Lưu khách xuống DB
        Long newLeadId = crmLeadRepository.save(lead).getId();

        // ========================================================
        // 🌟 BÓP CÒ: GỌI TRIGGER CHIA SỐ REAL-TIME NGAY LẬP TỨC
        // ========================================================
        try {
            crmLeadPoolService.distributeLeadsAuto(request.getPipelineId());
        } catch (Exception e) {
            System.err.println("⚠️ Khách đã vào Ao, nhưng chia tự động đang kẹt: " + e.getMessage());
        }

        return newLeadId;
    }

    @Override
    @Transactional
    public void updateLeadInfo(Long id, LeadUpdateRequest request) {
        CrmLead lead = crmLeadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Lead"));

        lead.setServiceId(request.getServiceId());
        lead.setExpectedRevenue(request.getExpectedRevenue());
        lead.setExpectedClosingDate(request.getExpectedClosingDate());

        crmLeadRepository.save(lead);
    }

    // ====================================================================
    // 🌟 LOGIC CHỐT ĐƠN KÉO THẺ CÓ VÁ 4 LỖ HỔNG BẢO MẬT DOANH THU
    // ====================================================================
    @Override
    @Transactional
    public void updateLeadStage(Long leadId, Long newStageId, BigDecimal actualRevenue, String transactionCode, Long lostReasonId) {
        CrmLead lead = crmLeadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng"));

        CrmStage newStage = crmStageRepository.findById(newStageId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bước này"));

        // ==========================================
        // 🌟 NẾU LÀ CỘT THÀNH CÔNG (WON)
        // ==========================================
        if (newStage.getIsWonStage() != null && newStage.getIsWonStage()) {

            // CASE 1: ĐƠN 0 ĐỒNG / HỖ TRỢ (UI gửi actualRevenue = 0)
            if (actualRevenue != null && actualRevenue.compareTo(BigDecimal.ZERO) == 0) {
                lead.setActualRevenue(BigDecimal.ZERO);
                lead.setTransactionCode("FREE_SUPPORT");
            }
            // CASE 2: ĐƠN CÓ DOANH THU THỰC -> BẮT BUỘC CHECK MÃ
            else {
                if (transactionCode == null || transactionCode.trim().isEmpty()) {
                    throw new RuntimeException("❌ Bắt buộc phải cung cấp Mã đối soát (TxnRef / VNPAY) cho đơn hàng có giá trị.");
                }

                String cleanCode = transactionCode.trim();

                // 🚨 VÁ LỖI 1: DOUBLE DIPPING (Chống xài chung 1 mã cho 2 khách)
                if (crmLeadRepository.existsByTransactionCode(cleanCode)) {
                    throw new RuntimeException("❌ Mã giao dịch [" + cleanCode + "] ĐÃ ĐƯỢC SỬ DỤNG. Hệ thống không cho phép dùng 1 mã chốt 2 khách!");
                }

                // 🔍 TRA CỨU BẢNG PAYMENT
                PaymentTransaction payment = paymentTransactionRepository.findByTxnRefOrTransactionNo(cleanCode)
                        .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy mã giao dịch: " + cleanCode + " trên hệ thống."));

                // Kiểm tra status
                if (!"SUCCESS".equals(payment.getStatus().name())) {
                    throw new RuntimeException("❌ Giao dịch này đang ở trạng thái: " + payment.getStatus() + ". Khách chưa thanh toán thành công!");
                }

                // 🚨 VÁ LỖI 2: MISMATCHED USER (Chống râu ông nọ cắm cằm bà kia)
                if (lead.getStudentId() != null && payment.getUserId() != null) {
                    if (!lead.getStudentId().equals(payment.getUserId())) {
                        throw new RuntimeException("❌ Mã thanh toán này được thực hiện bởi một Học viên khác. Bạn đang gán sai người!");
                    }
                }

                // 🚨 VÁ LỖI 4: CHẶN ĐƠN CỌC (DEPOSIT)
                if (payment.getTransactionType() != null && payment.getTransactionType().name().contains("DEPOSIT")) {
                    throw new RuntimeException("❌ Đây là giao dịch ĐẶT CỌC. Chỉ kéo thẻ sang Cột Thành Công khi khách đã hoàn tất thanh toán (FULL)!");
                }

                // 🌟 GHI NHẬN DOANH THU SAU KHI ĐÃ TRỪ VOUCHER (Lấy trường amount của payment)
                // Nếu khách thanh toán Full (VD: 70% còn lại), Sale được hưởng KPI của cả phần Cọc (Expected Revenue)
                BigDecimal finalKpiRevenue = lead.getExpectedRevenue() != null && lead.getExpectedRevenue().compareTo(payment.getAmount()) > 0
                        ? lead.getExpectedRevenue()
                        : payment.getAmount();

                lead.setActualRevenue(finalKpiRevenue);
                lead.setTransactionCode(cleanCode);
            }

            lead.setExpectedClosingDate(LocalDateTime.now());
        }

        // ==========================================
        // 🌟 NẾU LÀ CỘT THẤT BẠI (LOST)
        // ==========================================
        else if (newStage.getIsLostStage() != null && newStage.getIsLostStage()) {
            if (lostReasonId == null) {
                throw new RuntimeException("Bắt buộc phải chọn lý do rớt.");
            }
            lead.setLostReasonId(lostReasonId);
        }

        // Cập nhật Cột & Thời gian
        lead.setStageId(newStageId);
        lead.setUpdatedAt(LocalDateTime.now());
        crmLeadRepository.save(lead);
    }

    @Override
    @Transactional
    public void assignLead(Long id, Long assigneeId) {
        CrmLead lead = crmLeadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Lead"));

        lead.setAssignedTo(assigneeId);
        lead.setSlaDeadline(LocalDateTime.now().plusHours(4));
        crmLeadRepository.save(lead);
    }

    @Override
    @Transactional
    public void addActivity(Long leadId, ActivityCreateRequest request, Long userId) {
        CrmActivity activity = CrmActivity.builder()
                .leadId(leadId)
                .activityType(request.getActionType())
                .content(request.getDescription())
                .createdBy(userId)
                .build();
        crmActivityRepository.save(activity);

        CrmLead lead = crmLeadRepository.findById(leadId).orElseThrow();
        lead.setLastInteractionAt(LocalDateTime.now());
        crmLeadRepository.save(lead);
    }

    @Override
    public List<CrmActivity> getLeadActivities(Long leadId) {
        return crmActivityRepository.findByLeadIdOrderByCreatedAtDesc(leadId);
    }

    @Override
    @Transactional
    public void markAsWon(Long leadId) {
        CrmLead lead = crmLeadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead không tồn tại"));

        Long wonStageId = crmStageRepository.findWonStageIdByPipeline(lead.getPipelineId())
                .orElseThrow(() -> new RuntimeException("Pipeline này chưa cấu hình bước Thành công"));

        lead.setStageId(wonStageId);
        lead.setLastInteractionAt(LocalDateTime.now());
        crmLeadRepository.save(lead);
    }

    @Override
    @Transactional
    public void markAsLost(Long leadId, LeadLostRequest request) {
        CrmLead lead = crmLeadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead không tồn tại"));

        Long lostStageId = crmStageRepository.findLostStageIdByPipeline(lead.getPipelineId())
                .orElseThrow(() -> new RuntimeException("Pipeline này chưa cấu hình bước Thất bại"));

        lead.setStageId(lostStageId);
        lead.setLostReasonId(request.getLostReasonId());
        lead.setLastInteractionAt(LocalDateTime.now());
        crmLeadRepository.save(lead);
    }

    @Override
    @Transactional
    public void addTag(Long leadId, Long tagId) {
        CrmLeadTag leadTag = CrmLeadTag.builder()
                .leadId(leadId)
                .tagId(tagId)
                .build();
        crmLeadTagRepository.save(leadTag);
    }

    @Override
    @Transactional
    public void removeTag(Long leadId, Long tagId) {
        crmLeadTagRepository.deleteByLeadIdAndTagId(leadId, tagId);
    }

    @Override
    @Transactional
    public void createLeadFromSystemEvent(Long studentId, String configKey, String utmSource, Map<String, Object> additionalData) {
        String pipelineIdStr = systemConfigRepository.findByKey(configKey)
                .map(SystemConfig::getValue)
                .orElseThrow(() -> new RuntimeException("Chưa cấu hình luồng cho sự kiện: " + configKey));

        Long pipelineId = Long.parseLong(pipelineIdStr);

        Long firstStageId = crmStageRepository.findFirstByPipelineIdOrderByOrderIndexAsc(pipelineId)
                .map(CrmStage::getId)
                .orElseThrow(() -> new RuntimeException("Pipeline đích chưa có Stage nào."));

        // ========================================================
        // 🌟 TẠO TÚI CUSTOM DATA VÀ NHỒI THÔNG TIN VÀO
        // ========================================================
        Map<String, Object> customData = new HashMap<>();

        // 1. Gắn các thông tin linh hoạt mà module khác truyền sang (VD: workshop_id, disc_score...)
        if (additionalData != null && !additionalData.isEmpty()) {
            customData.putAll(additionalData);
        }

        // 2. Móc Profile học viên để đảm bảo Kanban luôn có Tên + SĐT hiển thị
        studentProfileRepository.findByUserId(studentId).ifPresent(profile -> {
            // Không ghi đè nếu module kia đã cố tình truyền raw_name/raw_phone sang
            customData.putIfAbsent("raw_name", profile.getFullName());
            customData.putIfAbsent("raw_phone", profile.getPhone());
        });

        // 3. Đóng dấu thời gian hệ thống tự động ghi nhận
        customData.put("system_event_at", LocalDateTime.now().toString());

        CrmLead lead = CrmLead.builder()
                .studentId(studentId)
                .pipelineId(pipelineId)
                .stageId(firstStageId)
                .utmSource(utmSource)
                .customData(customData) // 🌟 Gắn cái túi thần kỳ vào đây
                .version(1)
                .lastInteractionAt(LocalDateTime.now())
                .build();

        // Lưu khách xuống DB
        crmLeadRepository.save(lead);

        // ========================================================
        // 🌟 BÓP CÒ: GỌI TRIGGER CHIA SỐ REAL-TIME NGAY LẬP TỨC
        // ========================================================
        try {
            crmLeadPoolService.distributeLeadsAuto(pipelineId);
        } catch (Exception e) {
            System.err.println("⚠️ Hệ thống đã tạo Lead, nhưng chia tự động đang kẹt: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Long quickCaptureByInstructor(QuickCaptureRequest request, Long instructorId) {
        // 1. Lấy cấu hình Pipeline động từ bảng system_configs
        String configKey = "INSTRUCTOR_QUICK_CAPTURE_PIPELINE";
        String pipelineIdStr = systemConfigRepository.findByKey(configKey)
                .map(SystemConfig::getValue)
                .orElseThrow(() -> new RuntimeException("Chưa cấu hình luồng Pipeline cho Giảng viên. Vui lòng thêm key: " + configKey));

        Long pipelineId = Long.parseLong(pipelineIdStr);

        // 2. Lấy Stage đầu tiên của Pipeline
        CrmStage firstStage = crmStageRepository.findFirstByPipelineIdOrderByOrderIndexAsc(pipelineId)
                .orElseThrow(() -> new RuntimeException("Pipeline đích chưa có bước (Stage) nào."));

        // 3. Đóng gói dữ liệu (Custom Data)
        Map<String, Object> customData = new HashMap<>();
        customData.put("instructor_rating", request.getInstructorRating());
        customData.put("captured_from_class_id", request.getClassId());
        customData.put("system_event_at", LocalDateTime.now().toString());

        // Móc Profile học viên để hiển thị Kanban
        studentProfileRepository.findByUserId(request.getStudentId()).ifPresent(profile -> {
            customData.putIfAbsent("raw_name", profile.getFullName());
            customData.putIfAbsent("raw_phone", profile.getPhone());
        });

        // 4. Khởi tạo Lead
        CrmLead lead = CrmLead.builder()
                .studentId(request.getStudentId())
                .classId(request.getClassId())
                .pipelineId(pipelineId)
                .stageId(firstStage.getId())
                .utmSource("INSTRUCTOR_REFERRAL") // Đánh dấu nguồn từ Giảng viên
                .customData(customData)
                .version(1)
                .lastInteractionAt(LocalDateTime.now())
                .build();

        // Lưu khách xuống DB
        Long newLeadId = crmLeadRepository.save(lead).getId();

        // 5. Gắn Tags (Lưu vào bảng crm_lead_tags)
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            for (Long tagId : request.getTagIds()) {
                this.addTag(newLeadId, tagId); // Tái sử dụng hàm addTag có sẵn của bạn
            }
        }

        // 6. Ghi chú (Lưu vào bảng crm_activities)
        if (request.getQuickNote() != null && !request.getQuickNote().trim().isEmpty()) {
            CrmActivity activity = CrmActivity.builder()
                    .leadId(newLeadId)
                    .activityType("NOTE")
                    .content("⚡ Ghi chú từ Giảng viên: " + request.getQuickNote())
                    .createdBy(instructorId)
                    .build();
            crmActivityRepository.save(activity);
        }

        // 7. Bóp cò: Tự động chia số cho đội Sale
        try {
            crmLeadPoolService.distributeLeadsAuto(pipelineId);
        } catch (Exception e) {
            System.err.println("⚠️ Hệ thống đã tạo Lead từ Giảng viên, nhưng chia tự động đang kẹt: " + e.getMessage());
        }

        return newLeadId;
    }
}