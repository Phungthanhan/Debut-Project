package org.example.goalinproject.customer_relationship_management.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.listener.CrmAutomationTriggerListener;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadPoolService;
import org.example.goalinproject.customer_relationship_management.service.LmsIntegrationService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadService;
import org.example.goalinproject.customer_relationship_management.enums.LeadStage;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmLeadServiceImpl implements CrmLeadService {

    private final CrmLeadRepository crmLeadRepository;
    private final CrmActivityRepository crmActivityRepository;
    private final CrmStageRepository crmStageRepository;
    private final CrmSaleProfileRepository crmSaleProfileRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final SystemConfigRepository systemConfigRepository;
    private final CrmLeadSourceRepository crmLeadSourceRepository;
    private final CrmTaskRepository crmTaskRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final CrmSalesKpiRepository kpiRepository;
    @Lazy
    private final CrmLeadPoolService crmLeadPoolService;
    private final CrmTagRepository crmTagRepository;
    private final LmsIntegrationService lmsIntegrationService;
    private final ApplicationEventPublisher eventPublisher;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListResponse> searchLeads(LeadSearchRequest request, Pageable pageable) {
        Page<LeadListResponse> page = crmLeadRepository.searchLeadsDynamic(request, pageable);

        // 🌟 BATCH FETCHING: Gom ID nhân viên và map Email (Tối ưu hiệu năng, không làm N+1 query)
        Set<Long> assigneeIds = page.getContent().stream()
                .map(LeadListResponse::getAssignedTo)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (!assigneeIds.isEmpty()) {
            Map<Long, String> emailMap = userRepository.findAllById(assigneeIds).stream()
                    .collect(Collectors.toMap(User::getId, User::getEmail));

            page.getContent().forEach(dto -> {
                if (dto.getAssignedTo() != null) {
                    dto.setAssigneeEmail(emailMap.getOrDefault(dto.getAssignedTo(), "N/A"));
                }
            });
        }

        return page;
    }

    @Override
    @Transactional(readOnly = true)
    public LeadDetailResponse getLeadDetail(Long id) {
        CrmLead lead = crmLeadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng tiềm năng"));

        String leadName = lead.getFullName() != null ? lead.getFullName() : "Khách vãng lai";
        String leadPhone = lead.getPhone() != null ? lead.getPhone() : "Chưa cập nhật";

        if (lead.getStudentId() != null) {
            var profileOpt = studentProfileRepository.findByUserId(lead.getStudentId());
            if (profileOpt.isPresent()) {
                leadName = profileOpt.get().getFullName();
                leadPhone = profileOpt.get().getPhone();
            }
        }

        List<Long> tagsFromLead = lead.getTagIds() != null ? lead.getTagIds() : new ArrayList<>();
        List<LeadDetailResponse.TagInfoDto> tagInfos = new ArrayList<>();

        if (!tagsFromLead.isEmpty()) {
            tagInfos = crmTagRepository.findAllById(tagsFromLead).stream()
                    .map(t -> LeadDetailResponse.TagInfoDto.builder()
                            .id(t.getId())
                            .name(t.getName())
                            .color(t.getColor())
                            .build())
                    .collect(Collectors.toList());
        }

        String interestedService = "";
        if (lead.getCustomData() != null && lead.getCustomData().containsKey("interestedService")) {
            interestedService = lead.getCustomData().get("interestedService").toString();
        }

        // 🌟 LẤY EMAIL CỦA NHÂN VIÊN PHỤ TRÁCH
        String assigneeEmail = null;
        if (lead.getAssignedTo() != null) {
            assigneeEmail = userRepository.findById(lead.getAssignedTo())
                    .map(User::getEmail)
                    .orElse(null);
        }

        return LeadDetailResponse.builder()
                .id(lead.getId())
                .isSubscribedEmail(lead.getIsSubscribedEmail() != null ? lead.getIsSubscribedEmail() : false)
                .interestedService(interestedService)
                .studentId(lead.getStudentId())
                .studentName(leadName)
                .phone(leadPhone)
                .stageId(lead.getStageId())
                .expectedRevenue(lead.getExpectedRevenue())
                .expectedClosingDate(lead.getExpectedClosingDate())
                .assignedTo(lead.getAssignedTo())
                .assigneeEmail(assigneeEmail) // 🌟 MAPPING VÀO RESPONSE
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

        // ========================================================
        // 🌟 TASK 1.1: CHẶN ĐỨNG TRÙNG LẶP SỐ ĐIỆN THOẠI BẰNG HARD-BLOCK
        // ========================================================
        String cleanPhone = request.getRawPhone() != null ? request.getRawPhone().replaceAll("[^0-9]", "") : null;
        if (cleanPhone != null && !cleanPhone.isEmpty()) {
            // (Lưu ý: Cần thêm hàm existsByPhone vào CrmLeadRepository nhé)
            if (crmLeadRepository.existsByPhone(cleanPhone)) {
                throw new RuntimeException("Khách hàng mang SĐT " + cleanPhone + " đã tồn tại trong hệ thống. Vui lòng kiểm tra lại ao khách hàng hoặc tìm kiếm.");
            }
        }

        Map<String, Object> customData = new HashMap<>();
        // Lưu ý: KHÔNG put raw_name, raw_phone vào đây nữa

        CrmLead lead = CrmLead.builder()
                .fullName(request.getRawName() != null ? request.getRawName() : "Khách chưa rõ tên") // 🌟 LƯU THẲNG VÀO CỘT MỚI
                .phone(cleanPhone) // 🌟 LƯU THẲNG VÀO CỘT MỚI
                // .email(request.getRawEmail()) // Mở ra nếu DTO của bạn có getRawEmail()
                .studentId(request.getStudentId())
                .serviceId(request.getServiceId())
                .utmSource(request.getUtmSource())
                .lastInteractionAt(LocalDateTime.now())
                .pipelineId(request.getPipelineId())
                .stageId(firstStage.getId())
                .customData(customData.isEmpty() ? null : customData)
                .build();

        // Lưu khách xuống DB
        Long newLeadId = crmLeadRepository.save(lead).getId();
        eventPublisher.publishEvent(new CrmAutomationTriggerListener.LeadTriggerEvent(lead.getId(), "LEAD_CREATED", null));

        // Trigger chia số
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
        CrmLead lead = crmLeadRepository.findById(id).orElseThrow();

        lead.setExpectedRevenue(request.getExpectedRevenue());
        lead.setExpectedClosingDate(request.getExpectedClosingDate());

        // 🌟 LƯU DỊCH VỤ VÀO CUSTOM DATA ĐỂ KHÔNG CẦN SỬA SQL
        Map<String, Object> customData = lead.getCustomData() == null ? new HashMap<>() : lead.getCustomData();
        customData.put("interestedService", request.getInterestedService());
        lead.setCustomData(customData);

        crmLeadRepository.save(lead);
    }

    // ====================================================================
    // 🌟 LOGIC CHỐT ĐƠN KÉO THẺ CÓ VÁ 4 LỖ HỔNG BẢO MẬT DOANH THU
    // ====================================================================
    @Override
    @Transactional
    public void updateLeadStage(Long leadId, Long newStageId, BigDecimal actualRevenue, String transactionCode, Long lostReasonId, Long modifierId) {
        CrmLead lead = crmLeadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng"));

        Long oldStageId = lead.getStageId();
        if (oldStageId.equals(newStageId)) return; // Không đổi cột thì thoát luôn

        CrmStage oldStage = crmStageRepository.findById(oldStageId).orElse(null);
        CrmStage newStage = crmStageRepository.findById(newStageId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bước này"));

        // ==============================================================
        // 🌟 1. LOGIC TỰ ĐỘNG GIẢI PHÓNG / CHIẾM DỤNG SỨC CHỨA
        // ==============================================================
        if (lead.getAssignedTo() != null && oldStage != null) {
            boolean wasActive = !Boolean.TRUE.equals(oldStage.getIsWonStage())
                    && !Boolean.TRUE.equals(oldStage.getIsLostStage());

            boolean isNowClosed = Boolean.TRUE.equals(newStage.getIsWonStage())
                    || Boolean.TRUE.equals(newStage.getIsLostStage());

            // Từ "Đang chăm" sang "Đã chốt/Rớt" -> GIẢM sức chứa
            if (wasActive && isNowClosed) {
                crmSaleProfileRepository.findByUserId(lead.getAssignedTo()).ifPresent(profile -> {
                    if (profile.getCurrentLeadsCount() > 0) {
                        profile.setCurrentLeadsCount(profile.getCurrentLeadsCount() - 1);
                        crmSaleProfileRepository.save(profile);
                    }
                });
            }
            // Kéo nhầm từ "Đã chốt/Rớt" về lại "Đang chăm" -> TĂNG sức chứa lại
            else if (!wasActive && !isNowClosed) {
                crmSaleProfileRepository.findByUserId(lead.getAssignedTo()).ifPresent(profile -> {
                    profile.setCurrentLeadsCount(profile.getCurrentLeadsCount() + 1);
                    crmSaleProfileRepository.save(profile);
                });
            }
        }

        // ==========================================
        // 🌟 2. NẾU LÀ CỘT THÀNH CÔNG (WON)
        // ==========================================
        if (newStage.getIsWonStage() != null && newStage.getIsWonStage()) {

            // ❌ (ĐÃ XÓA ĐOẠN CHECK BẮT BUỘC CÓ serviceId Ở ĐÂY)

            // KỊCH BẢN A: ĐƠN 0 ĐỒNG / HỖ TRỢ
            if (actualRevenue != null && actualRevenue.compareTo(BigDecimal.ZERO) == 0) {
                lead.setActualRevenue(BigDecimal.ZERO);
                lead.setExpectedRevenue(BigDecimal.ZERO); // 🌟 ĐỒNG BỘ: Ép số dự kiến về 0 để Kanban không cộng dồn tiền ảo
                lead.setTransactionCode("FREE_SUPPORT_" + System.currentTimeMillis());
            }

            // KỊCH BẢN B: ĐƠN CÓ DOANH THU THỰC -> BẮT BUỘC CHECK MÃ KẾ TOÁN
            else {
                if (transactionCode == null || transactionCode.trim().isEmpty()) {
                    throw new RuntimeException("❌ Bắt buộc phải cung cấp Mã đối soát (TxnRef / VNPAY) cho đơn hàng có giá trị.");
                }

                String cleanCode = transactionCode.trim();

                if (crmLeadRepository.existsByTransactionCode(cleanCode)) {
                    throw new RuntimeException("❌ Mã giao dịch này đã được gán cho một khách hàng khác!");
                }

                PaymentTransaction payment = paymentTransactionRepository.findByTxnRefOrTransactionNo(cleanCode)
                        .orElseThrow(() -> new RuntimeException("❌ Mã giao dịch không tồn tại. Vui lòng kiểm tra lại khách đã thanh toán chưa."));

                if (payment.getUserId() == null) {
                    throw new RuntimeException("❌ Giao dịch này chưa gắn với tài khoản nào. Vui lòng liên hệ kỹ thuật.");
                }

                // Chống râu ông nọ cắm cằm bà kia
                if (lead.getStudentId() != null && !lead.getStudentId().equals(payment.getUserId())) {
                    throw new RuntimeException("❌ Mã thanh toán này được thực hiện bởi một Học viên khác. Bạn đang gán sai người!");
                }else if (!lead.getStudentId().equals(payment.getUserId())) {
                    // LỖI: Lead có chủ, hóa đơn có chủ, nhưng là 2 người khác nhau!
                    throw new RuntimeException("❌ Mã thanh toán này được thực hiện bởi một Học viên khác. Bạn đang gán sai người!");
                }


                // Chặn đơn cọc
                if (payment.getTransactionType() != null && payment.getTransactionType().name().contains("DEPOSIT")) {
                    throw new RuntimeException("❌ Đây là giao dịch ĐẶT CỌC. Chỉ kéo thẻ sang Cột Thành Công khi khách đã hoàn tất thanh toán (FULL)!");
                }

                // 🌟 FIX LỖI DOANH THU: Lấy đúng 100% số tiền kế toán ghi nhận, không lấy số KPI dự kiến ảo nữa
                lead.setActualRevenue(payment.getAmount());
                lead.setExpectedRevenue(payment.getAmount()); // 🌟 ĐỒNG BỘ CẬP NHẬT LÊN KANBAN
                lead.setTransactionCode(cleanCode);

                // Gắn luôn ID của người thanh toán vào Lead
                lead.setStudentId(payment.getUserId());
            }

            // ==============================================================
            // TỰ ĐỘNG CHUYỂN ĐỔI LEAD THÀNH HỌC VIÊN LMS
            // ==============================================================
            if (lead.getStudentId() == null) {
                String nameToUse = lead.getFullName() != null ? lead.getFullName() : "Học viên CRM";
                String phoneToUse = lead.getPhone() != null ? lead.getPhone() : "";

                if (phoneToUse.isEmpty()) {
                    throw new RuntimeException("❌ Không thể chốt đơn: Khách hàng bị thiếu số điện thoại để tạo tài khoản LMS.");
                }

                // Gọi Facade để tạo User & Profile bên LMS
                Long newStudentId = lmsIntegrationService.convertLeadToStudent(nameToUse, phoneToUse, lead.getEmail());
                lead.setStudentId(newStudentId);
            }

            // ❌ (ĐÃ XÓA lead.setServiceId(serviceId);)
            lead.setExpectedClosingDate(LocalDateTime.now());
        }

        // ==========================================
        // 🌟 3. NẾU LÀ CỘT THẤT BẠI (LOST)
        // ==========================================
        if (newStage.getIsLostStage() != null && newStage.getIsLostStage()) {
            if (lostReasonId == null) throw new RuntimeException("Bắt buộc phải chọn lý do rớt.");
            lead.setLostReasonId(lostReasonId);
        } else {
            // 🌟 FIX: Nếu kéo sang cột KHÔNG phải cột Rớt, phải clear lý do rớt cũ đi
            lead.setLostReasonId(null);
        }
        // 🌟 4. LƯU THÔNG TIN LẠI
        lead.setStageId(newStageId);
        lead.setUpdatedAt(LocalDateTime.now());
        if (modifierId != null) {
            lead.setUpdatedBy(modifierId);
        }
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
                .outcome(request.getOutcome())
                .content(request.getDescription())
                .isPinned(request.getIsPinned() != null ? request.getIsPinned() : false)
                .metadata(request.getMetadata())
                .createdBy(userId)
                .build();

        crmActivityRepository.save(activity);

        // Cập nhật lại thời gian tương tác cuối của Lead để chống "Khách bị bỏ quên"
        CrmLead lead = crmLeadRepository.findById(leadId).orElseThrow();
        lead.setLastInteractionAt(LocalDateTime.now());
        // TẮT CẢNH BÁO SLA
        if (lead.getFirstInteractionAt() == null) {
            lead.setFirstInteractionAt(LocalDateTime.now());
        }
// SET NEXT ACTION
        if (request.getNextActionAt() != null) {
            lead.setNextActionAt(request.getNextActionAt());
            lead.setNextActionNote(request.getNextActionNote());
        }
        crmLeadRepository.save(lead);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrmActivity> getLeadActivities(Long leadId) {
        return crmActivityRepository.findByLeadIdOrderByIsPinnedDescCreatedAtDesc(leadId);
    }

    @Override
    @Transactional
    public void markAsWon(Long leadId, LeadWonRequest request, Long modifierId) {
        CrmLead lead = crmLeadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead không tồn tại"));

        // 🌟 1. Tự động tìm ID của bước Thành công thuộc về Pipeline của khách hàng này
        Long wonStageId = crmStageRepository.findWonStageIdByPipeline(lead.getPipelineId())
                .orElseThrow(() -> new RuntimeException("Pipeline này chưa cấu hình bước Thành công"));

        // 🌟 2. Tái sử dụng lại toàn bộ hàm updateLeadStage để tận dụng logic kiểm tra Mã giao dịch, LMS, Sức chứa...
        this.updateLeadStage(
                leadId,
                wonStageId,
                request.getActualRevenue(),
                request.getTransactionCode(),
                null, // Không có lostReasonId
                modifierId
        );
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
        CrmLead lead = crmLeadRepository.findById(leadId).orElseThrow();
        if (lead.getTagIds() == null) lead.setTagIds(new ArrayList<>());

        if (!lead.getTagIds().contains(tagId)) {
            lead.getTagIds().add(tagId);
            crmLeadRepository.save(lead);

            eventPublisher.publishEvent(new CrmAutomationTriggerListener.LeadTriggerEvent(leadId, "TAG_ADDED", String.valueOf(tagId)));
        }
    }

    @Override
    @Transactional
    public void removeTag(Long leadId, Long tagId) {
        CrmLead lead = crmLeadRepository.findById(leadId).orElseThrow();
        if (lead.getTagIds() != null && lead.getTagIds().contains(tagId)) {
            lead.getTagIds().remove(tagId);
            crmLeadRepository.save(lead);
        }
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
        // 🌟 TÁCH LẤY TÊN VÀ SĐT ĐỂ ĐƯA VÀO CỘT CỨNG
        // ========================================================
        String finalName = "Học viên #" + studentId;
        String finalPhone = null;

        var profileOpt = studentProfileRepository.findByUserId(studentId);
        if (profileOpt.isPresent()) {
            finalName = profileOpt.get().getFullName();
            finalPhone = profileOpt.get().getPhone();
        }

        // ========================================================
        // 🌟 TẠO TÚI CUSTOM DATA CHỈ CHỨA CÁC THÔNG TIN PHỤ
        // ========================================================
        Map<String, Object> customData = new HashMap<>();

        // 1. Gắn các thông tin linh hoạt mà module khác truyền sang (VD: workshop_id, disc_score...)
        if (additionalData != null && !additionalData.isEmpty()) {
            customData.putAll(additionalData);
        }

        // 2. Đóng dấu thời gian hệ thống tự động ghi nhận
        customData.put("system_event_at", LocalDateTime.now().toString());

        // 3. Khởi tạo Lead với các cột tĩnh
        CrmLead lead = CrmLead.builder()
                .fullName(finalName) // 🌟 GÁN THẲNG VÀO CỘT MỚI
                .phone(finalPhone)   // 🌟 GÁN THẲNG VÀO CỘT MỚI
                .studentId(studentId)
                .pipelineId(pipelineId)
                .stageId(firstStageId)
                .utmSource(utmSource)
                .customData(customData.isEmpty() ? null : customData)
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

        // 3. Lấy Profile học viên để nhét vào cột cứng
        String finalName = "Học viên #" + request.getStudentId();
        String finalPhone = null;

        var profileOpt = studentProfileRepository.findByUserId(request.getStudentId());
        if (profileOpt.isPresent()) {
            finalName = profileOpt.get().getFullName();
            finalPhone = profileOpt.get().getPhone();
        }
        if (crmLeadRepository.findFirstByStudentId(request.getStudentId()) != null) {
            throw new RuntimeException("Học viên này đã tồn tại trong hệ thống CRM.");
        }
        if (finalPhone != null && !finalPhone.isEmpty()) {
            String cleanPhone = finalPhone.replaceAll("[^0-9]", "");
            if (crmLeadRepository.existsByPhone(cleanPhone)) {
                throw new RuntimeException("Số điện thoại của Học viên này đã tồn tại trong hệ thống CRM.");
            }
        }

        // 4. Đóng gói dữ liệu phụ (Custom Data)
        Map<String, Object> customData = new HashMap<>();
        customData.put("instructor_rating", request.getInstructorRating());
        customData.put("captured_from_class_id", request.getClassId());
        customData.put("system_event_at", LocalDateTime.now().toString());

        // 5. Khởi tạo Lead
        CrmLead lead = CrmLead.builder()
                .fullName(finalName) // 🌟 GÁN THẲNG VÀO CỘT MỚI
                .phone(finalPhone)   // 🌟 GÁN THẲNG VÀO CỘT MỚI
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

        // 6. Gắn Tags (Lưu vào bảng crm_lead_tags)
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            for (Long tagId : request.getTagIds()) {
                this.addTag(newLeadId, tagId);
            }
        }

        // 7. Ghi chú (Lưu vào bảng crm_activities)
        if (request.getQuickNote() != null && !request.getQuickNote().trim().isEmpty()) {
            CrmActivity activity = CrmActivity.builder()
                    .leadId(newLeadId)
                    .activityType("NOTE")
                    .content("⚡ Ghi chú từ Giảng viên: " + request.getQuickNote())
                    .createdBy(instructorId)
                    .build();
            crmActivityRepository.save(activity);
        }

        // 8. Bóp cò: Tự động chia số cho đội Sale
        try {
            crmLeadPoolService.distributeLeadsAuto(pipelineId);
        } catch (Exception e) {
            System.err.println("⚠️ Hệ thống đã tạo Lead từ Giảng viên, nhưng chia tự động đang kẹt: " + e.getMessage());
        }

        return newLeadId;
    }

    // ====================================================================
    // 🌟 XÓA KHÁCH HÀNG (KÈM DỌN DẸP RÁC HỆ THỐNG)
    // ====================================================================
    @Override
    @Transactional
    public void deleteLead(Long id) {
        CrmLead lead = crmLeadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng để xóa"));

        // 🌟 DỌN DẸP 1: Xóa toàn bộ lịch sử chăm sóc, ghi chú, log gọi điện
        crmActivityRepository.deleteByLeadId(id);

        // 🌟 DỌN DẸP 2: (Tags) -> Không cần làm gì cả!
        // Vì tagIds giờ là một mảng nằm ngay trong entity CrmLead,
        // khi xóa dòng Lead này, mảng tags tự động bay màu sạch sẽ, không để lại rác!

        // (Tùy chọn) Nếu sau này bạn có bảng Task (Nhắc hẹn) tự quản lý ID,
        // hãy nhớ gọi crmTaskRepository.deleteByLeadId(id) ở đây nhé.

        // Cuối cùng: Xóa khách hàng
        crmLeadRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void updateActivity(Long activityId, ActivityUpdateRequest request, Long userId) {
        CrmActivity activity = crmActivityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ghi chú"));

        // (Tùy chọn) Phân quyền: Chỉ người tạo ra ghi chú mới được sửa nó
        if (!activity.getCreatedBy().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền sửa ghi chú của người khác!");
        }

        if (request.getDescription() != null) {
            activity.setContent(request.getDescription());
        }
        if (request.getIsPinned() != null) {
            activity.setIsPinned(request.getIsPinned());
        }

        activity.setUpdatedAt(LocalDateTime.now()); // Đánh dấu thời gian sửa
        crmActivityRepository.save(activity);
    }

    // ==========================================
    // 🌟 LOGIC API: XÓA GHI CHÚ
    // ==========================================
    @Override
    @Transactional
    public void deleteActivity(Long activityId, Long userId) {
        CrmActivity activity = crmActivityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ghi chú"));

        // Chỉ người tạo mới được xóa (Có thể bỏ qua nếu userId là Admin)
        if (!activity.getCreatedBy().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền xóa ghi chú của người khác!");
        }

        crmActivityRepository.delete(activity);
    }

    @Override
    @Transactional
    public int bulkUpdateStage(BulkStageUpdateRequest request, Long userId) {
        List<CrmLead> leads = crmLeadRepository.findAllById(request.getLeadIds());
        for(CrmLead lead : leads) {
            lead.setStageId(request.getTargetStageId());
            lead.setUpdatedBy(userId);
        }
        crmLeadRepository.saveAll(leads);
        return leads.size();
    }

    @Override
    @Transactional(readOnly = true)
    public SaleKpiResponse getCurrentMonthKpi(Long userId) {
        String currentMonth = java.time.YearMonth.now().format(java.time.format.DateTimeFormatter.ofPattern("MM-yyyy"));
        // Bạn có kpiRepository rồi, hãy tái sử dụng
        org.example.goalinproject.entity.CrmSalesKpi kpi = kpiRepository.findBySalesIdAndPeriodTypeAndTargetPeriod(userId, "MONTH", currentMonth).orElse(null);

        if (kpi == null || kpi.getTargetRevenue() == null) {
            return SaleKpiResponse.builder().target(BigDecimal.ZERO).actual(BigDecimal.ZERO).percentage(0.0).build();
        }

        Long wonStageId = crmStageRepository.findWonStageIdByPipeline(1L).orElse(0L);
        List<Object[]> actuals = crmLeadRepository.getStaffActualPerformance(userId, currentMonth, wonStageId);

        BigDecimal actualRev = BigDecimal.ZERO;
        if (!actuals.isEmpty() && actuals.get(0) != null) {
            actualRev = actuals.get(0)[1] != null ? new java.math.BigDecimal(actuals.get(0)[1].toString()) : BigDecimal.ZERO;
        }

        double percent = actualRev.divide(kpi.getTargetRevenue(), 4, java.math.RoundingMode.HALF_UP).doubleValue() * 100;
        return SaleKpiResponse.builder().target(kpi.getTargetRevenue()).actual(actualRev).percentage(percent).build();
    }

    @Override
    public List<CrmTask> findByLeadIdOrderByDueDateDesc(Long leadId) {
        return crmTaskRepository.findByLeadIdOrderByDueDateDesc(leadId);
    }
}