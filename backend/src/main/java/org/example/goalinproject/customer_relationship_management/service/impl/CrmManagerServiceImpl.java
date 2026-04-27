package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.customer_relationship_management.service.CrmAuditLogService;
import org.example.goalinproject.disc.enums.VerificationChannel;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.customer_relationship_management.service.CrmManagerService;
import org.example.goalinproject.user.enums.UserStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmManagerServiceImpl implements CrmManagerService {

    private final CrmSaleProfileRepository saleProfileRepository;
    private final CrmSalesKpiRepository kpiRepository;
    private final CrmLeadRepository crmLeadRepository;
    private final CrmAuditLogRepository auditLogRepository;
    private final VerificationCodeRepository verificationCodeRepository;
    private final CrmStageRepository crmStageRepository;
    private final CrmAuditLogService crmAuditLogService;
    private final NotificationFacadeService notificationFacadeService;
    private final CrmLostReasonRepository lostReasonRepository;
    private final CrmSalePipelineConfigRepository pipelineConfigRepository;
    private final CrmPipelineRepository crmPipelineRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CrmRoleAutomationRuleRepository crmRoleAutomationRuleRepository;


    @Override
    @Transactional(readOnly = true)
    public List<StaffStatusResponse> getAllStaffStatus() {
        List<CrmSaleProfile> profiles = saleProfileRepository.findAll();

        return profiles.stream().map(profile -> {
            List<CrmSalePipelineConfig> configs = pipelineConfigRepository.findByUserId(profile.getUserId());

            List<StaffStatusResponse.PipelineCapacityDto> pipelineConfigs = configs.stream().map(c ->
                    StaffStatusResponse.PipelineCapacityDto.builder()
                            .pipelineId(c.getPipelineId())
                            .maxCapacity(c.getMaxCapacity())
                            .build()
            ).collect(Collectors.toList());

            return StaffStatusResponse.builder()
                    .userId(profile.getUserId())
                    .maxLeadsCapacity(profile.getMaxLeadsCapacity())
                    .currentLeadsCount(profile.getCurrentLeadsCount())
                    .isAutoReceive(profile.getIsAutoReceive())
                    .pipelineConfigs(pipelineConfigs)
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void toggleStaffStatus(Long userId, Long managerId) {
        CrmSaleProfile profile = saleProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ của Sale này"));

        profile.setIsAutoReceive(!profile.getIsAutoReceive());
        saleProfileRepository.save(profile);

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("TOGGLE_STATUS")
                .description("Chuyển trạng thái nhận khách thành " + (profile.getIsAutoReceive() ? "ON" : "OFF"))
                .targetUserId(userId)
                .createdBy(managerId)
                .build());
    }

    @Override
    @Transactional
    public void bulkToggleStaffStatus(Boolean isAutoReceive) {
        saleProfileRepository.updateAllAutoReceiveStatus(isAutoReceive);
    }

    @Override
    @Transactional
    public void updateStaffCapacity(Long userId, Integer newCapacity, Long managerId) {
        CrmSaleProfile profile = saleProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ của Sale này"));

        Integer oldCapacity = profile.getMaxLeadsCapacity();
        profile.setMaxLeadsCapacity(newCapacity);
        saleProfileRepository.save(profile);

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("UPDATE_CAPACITY")
                .description("Thay đổi sức chứa từ " + oldCapacity + " thành " + newCapacity + " khách")
                .targetUserId(userId)
                .createdBy(managerId)
                .build());
    }

    @Override
    @Transactional
    public void reassignLeads(List<Long> leadIds, Long newAssigneeId, Long managerId) {
        List<CrmLead> leads = crmLeadRepository.findAllById(leadIds);

        // 1. Validate người nhận
        CrmSaleProfile newAssigneeProfile = saleProfileRepository.findByUserId(newAssigneeId)
                .orElseThrow(() -> new RuntimeException("LỖI: Nhân viên được chọn (ID #" + newAssigneeId + ") chưa được cấp không gian làm việc (Profile) Sale CRM."));

        int transferredCount = 0;

        for (CrmLead lead : leads) {
            String leadName = lead.getFullName() != null && !lead.getFullName().trim().isEmpty()
                    ? lead.getFullName()
                    : (lead.getPhone() != null ? lead.getPhone() : "Khách ID #" + lead.getId());

            // 2. Chặn khách đã Đóng (Won/Lost)
            CrmStage stage = crmStageRepository.findById(lead.getStageId()).orElse(null);
            if (stage != null && (Boolean.TRUE.equals(stage.getIsWonStage()) || Boolean.TRUE.equals(stage.getIsLostStage()))) {
                throw new RuntimeException("LỖI: Khách hàng '" + leadName + "' đã đóng (Thành công/Thất bại), tuyệt đối không được chuyển!");
            }

            Long oldAssigneeId = lead.getAssignedTo();

            // 3. Chặn chuyển cho chính mình
            if (newAssigneeId.equals(oldAssigneeId)) {
                throw new RuntimeException("LỖI: Khách hàng '" + leadName + "' đang được chăm sóc bởi chính Sale này. Không thể tự chuyển cho chính mình!");
            }

            // 4. Kiểm tra phân quyền Luồng (Pipeline)
            CrmSalePipelineConfig config = pipelineConfigRepository.findByUserIdAndPipelineId(newAssigneeId, lead.getPipelineId())
                    .orElseThrow(() -> new RuntimeException("LỖI PHÂN QUYỀN: Sale nhận (ID #" + newAssigneeId + ") KHÔNG ĐƯỢC PHÉP truy cập vào luồng của khách hàng '" + leadName + "'."));

            // 5. Kiểm tra sức chứa tại Luồng đó (Local Capacity)
            int currentInPipeline = crmLeadRepository.countActiveLeadsForSaleInPipeline(newAssigneeId, lead.getPipelineId());
            if (currentInPipeline + transferredCount >= config.getMaxCapacity()) {
                throw new RuntimeException("LỖI SỨC CHỨA: Quá trình chuyển thất bại vì Sale nhận (ID #" + newAssigneeId + ") sẽ bị VƯỢT mức trần cho phép tại luồng này (" + config.getMaxCapacity() + " khách).");
            }

            // 6. Rút khách khỏi người cũ (Nếu khách đang có chủ)
            if (oldAssigneeId != null) {
                // 🌟 CHỈ DÙNG ATOMIC UPDATE: Nhanh, chuẩn, chống Race Condition
                saleProfileRepository.updateCapacityAtomic(oldAssigneeId, -1);
            }

            // 7. Giao khách cho người mới
            lead.setAssignedTo(newAssigneeId);
            lead.setSlaDeadline(LocalDateTime.now().plusHours(4)); // Bắt buộc tương tác trong 4 giờ
            transferredCount++;

            // 8. Ghi Audit Log
            String sourceName = oldAssigneeId != null ? "Sale #" + oldAssigneeId : "Ao chung";
            auditLogRepository.save(CrmAuditLog.builder()
                    .actionType("REASSIGN_LEAD")
                    .description("Rút khách hàng '" + leadName + "' từ " + sourceName + " chuyển cho Sale #" + newAssigneeId)
                    .targetUserId(oldAssigneeId)
                    .targetLeadId(lead.getId())
                    .createdBy(managerId)
                    .build());
        }

        // 9. Kiểm tra sức chứa Tổng (Global Capacity)
        if (newAssigneeProfile.getCurrentLeadsCount() + transferredCount > newAssigneeProfile.getMaxLeadsCapacity()) {
            throw new RuntimeException("LỖI SỨC CHỨA TỔNG: Chuyển " + transferredCount + " khách sẽ làm Sale nhận vượt quá Tổng sức chứa tối đa (" + newAssigneeProfile.getMaxLeadsCapacity() + " khách). Hãy tăng sức chứa tổng trước khi chuyển!");
        }

        // 10. Lưu đồng loạt xuống DB
        if (transferredCount > 0) {
            // 🌟 CHỈ DÙNG ATOMIC UPDATE ĐỂ CỘNG SỨC CHỨA CHO NGƯỜI MỚI
            saleProfileRepository.updateCapacityAtomic(newAssigneeId, transferredCount);
        }

        crmLeadRepository.saveAll(leads);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KpiResponse> getKpisByPeriod(String periodType, String targetPeriod) {
        return kpiRepository.findByPeriodTypeAndTargetPeriod(periodType, targetPeriod).stream().map(kpi ->
                KpiResponse.builder()
                        .id(kpi.getId())
                        .salesId(kpi.getSalesId())
                        .periodType(kpi.getPeriodType())
                        .targetPeriod(kpi.getTargetPeriod())
                        .targetLeads(kpi.getTargetLeads())
                        .targetRevenue(kpi.getTargetRevenue())
                        .deadline(kpi.getDeadline())
                        .status(kpi.getStatus())
                        .proposedTargetLeads(kpi.getProposedTargetLeads())
                        .proposedTargetRevenue(kpi.getProposedTargetRevenue())
                        .proposedDeadline(kpi.getProposedDeadline())
                        .reviseReason(kpi.getReviseReason())
                        .build()
        ).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Long createKpi(KpiCreateRequest request, Long managerId) {
        if (kpiRepository.findBySalesIdAndPeriodTypeAndTargetPeriod(request.getSalesId(), request.getPeriodType(), request.getTargetPeriod()).isPresent()) {
            throw new RuntimeException("Nhân viên này đã được giao KPI cho kỳ " + request.getTargetPeriod());
        }
        if (request.getDeadline() != null && request.getDeadline().isBefore(LocalDate.now())) {
            throw new RuntimeException("Lỗi: Không được đặt Hạn chót KPI ở trong quá khứ!");
        }
        CrmSalesKpi kpi = CrmSalesKpi.builder()
                .salesId(request.getSalesId())
                .periodType(request.getPeriodType())
                .targetPeriod(request.getTargetPeriod())
                .targetLeads(request.getTargetLeads())
                .targetRevenue(request.getTargetRevenue())
                .deadline(request.getDeadline())
                .createdBy(managerId)
                .build();

        Long newKpiId = kpiRepository.save(kpi).getId();

        String periodName = "MONTH".equals(request.getPeriodType()) ? "Tháng " :
                ("QUARTER".equals(request.getPeriodType()) ? "Quý " : "Năm ");

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("CREATE_KPI")
                .description("Giao KPI " + periodName + request.getTargetPeriod() + " (Hạn chót: " + request.getDeadline() + ")")
                .targetUserId(request.getSalesId())
                .createdBy(managerId)
                .build());

        return newKpiId;
    }

    @Override
    @Transactional
    public void updateKpi(Long id, KpiUpdateRequest request, Long managerId) {
        CrmSalesKpi kpi = kpiRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy KPI"));

        kpi.setTargetLeads(request.getTargetLeads());
        kpi.setTargetRevenue(request.getTargetRevenue());
        if(request.getDeadline() != null) {
            kpi.setDeadline(request.getDeadline());
        }
        kpiRepository.save(kpi);

        String periodName = "MONTH".equals(kpi.getPeriodType()) ? "Tháng " :
                ("QUARTER".equals(kpi.getPeriodType()) ? "Quý " : "Năm ");

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("UPDATE_KPI")
                .description("Chỉnh sửa KPI " + periodName + kpi.getTargetPeriod())
                .targetUserId(kpi.getSalesId())
                .createdBy(managerId)
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public RevocationAnalyzeResponse analyzeRevocation(Long userId, java.util.Set<Long> newPipelineIds) {

        List<CrmSalePipelineConfig> oldConfigs = pipelineConfigRepository.findByUserId(userId);

        java.util.Set<Long> oldPipelineIds = oldConfigs.stream()
                .map(CrmSalePipelineConfig::getPipelineId)
                .collect(Collectors.toSet());

        java.util.Set<Long> revokedPipelines = oldPipelineIds.stream()
                .filter(id -> !newPipelineIds.contains(id))
                .collect(Collectors.toSet());

        if (revokedPipelines.isEmpty()) {
            return RevocationAnalyzeResponse.builder()
                    .hasRevokedPipelines(false)
                    .affectedLeadsCount(0)
                    .build();
        }

        int affectedCount = crmLeadRepository.countActiveLeadsInPipelines(userId, revokedPipelines);

        return RevocationAnalyzeResponse.builder()
                .hasRevokedPipelines(true)
                .affectedLeadsCount(affectedCount)
                .build();
    }

    @Override
    @Transactional
    public void updateAllowedPipelines(Long userId, PipelineAssignRequest request, Long managerId) {
        Set<Long> newPipelineIds = request.getPipelines().stream()
                .map(PipelineAssignRequest.PipelineConfigDto::getPipelineId)
                .collect(Collectors.toSet());

        List<CrmSalePipelineConfig> oldConfigs = pipelineConfigRepository.findByUserId(userId);
        Set<Long> oldPipelineIds = oldConfigs.stream().map(CrmSalePipelineConfig::getPipelineId).collect(Collectors.toSet());

        Set<Long> revokedPipelines = oldPipelineIds.stream()
                .filter(id -> !newPipelineIds.contains(id))
                .collect(Collectors.toSet());

        if (!revokedPipelines.isEmpty() && request.getDanglingAction() != null) {
            String action = request.getDanglingAction();
            int affectedCount = 0;

            if ("RETURN_TO_POOL".equals(action)) {
                affectedCount = crmLeadRepository.returnLeadsToPoolInPipelines(userId, revokedPipelines);

                // Trừ sức chứa của Sale bị tước quyền
                if (affectedCount > 0) {
                    CrmSaleProfile oldProfile = saleProfileRepository.findByUserId(userId).orElse(null);
                    if (oldProfile != null) {
                        oldProfile.setCurrentLeadsCount(Math.max(0, oldProfile.getCurrentLeadsCount() - affectedCount));
                        saleProfileRepository.save(oldProfile);
                    }
                }

            } else if ("REASSIGN".equals(action) && request.getNewAssigneeId() != null) {
                affectedCount = crmLeadRepository.reassignLeadsInPipelines(userId, request.getNewAssigneeId(), revokedPipelines, LocalDateTime.now().plusHours(4));

                if (affectedCount > 0) {
                    // Trừ sức chứa của Sale cũ
                    CrmSaleProfile oldProfile = saleProfileRepository.findByUserId(userId).orElse(null);
                    if (oldProfile != null) {
                        oldProfile.setCurrentLeadsCount(Math.max(0, oldProfile.getCurrentLeadsCount() - affectedCount));
                        saleProfileRepository.save(oldProfile);
                    }
                    // Cộng sức chứa cho Sale mới
                    CrmSaleProfile newProfile = saleProfileRepository.findByUserId(request.getNewAssigneeId()).orElse(null);
                    if (newProfile != null) {
                        newProfile.setCurrentLeadsCount(newProfile.getCurrentLeadsCount() + affectedCount);
                        saleProfileRepository.save(newProfile);
                    }
                }
            }
        }

        for (PipelineAssignRequest.PipelineConfigDto dto : request.getPipelines()) {
            CrmSalePipelineConfig config = pipelineConfigRepository.findByUserIdAndPipelineId(userId, dto.getPipelineId())
                    .orElse(CrmSalePipelineConfig.builder()
                            .userId(userId)
                            .pipelineId(dto.getPipelineId())
                            .isActive(true)
                            .build());

            config.setMaxCapacity(dto.getMaxCapacity() != null ? dto.getMaxCapacity() : 10);
            pipelineConfigRepository.save(config);
        }

        if (!newPipelineIds.isEmpty()) {
            pipelineConfigRepository.deleteByUserIdAndPipelineIdNotIn(userId, newPipelineIds);
        }

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("ASSIGN_PIPELINE_CAPACITY")
                .description("Cập nhật luồng & Sức chứa cho Sale #" + userId)
                .targetUserId(userId)
                .createdBy(managerId)
                .build());
    }

    @Override
    @Transactional
    public void importBulkKpis(KpiBulkCreateRequest request, Long managerId) {
        for (KpiBulkCreateRequest.KpiItem item : request.getItems()) {
            Optional<CrmSalesKpi> existingKpiOpt = kpiRepository.findBySalesIdAndPeriodTypeAndTargetPeriod(
                    item.getSalesId(), request.getPeriodType(), request.getTargetPeriod());

            if (existingKpiOpt.isPresent()) {
                CrmSalesKpi existingKpi = existingKpiOpt.get();
                if ("LOCKED".equals(existingKpi.getStatus())) {
                    throw new RuntimeException("KPI của nhân viên #" + item.getSalesId() + " đã bị khóa, không thể ghi đè.");
                }
                existingKpi.setTargetLeads(item.getTargetLeads());
                existingKpi.setTargetRevenue(item.getTargetRevenue());
                existingKpi.setDeadline(item.getDeadline());
                kpiRepository.save(existingKpi);
            } else {
                CrmSalesKpi newKpi = CrmSalesKpi.builder()
                        .salesId(item.getSalesId())
                        .periodType(request.getPeriodType())
                        .targetPeriod(request.getTargetPeriod())
                        .targetLeads(item.getTargetLeads())
                        .targetRevenue(item.getTargetRevenue())
                        .deadline(item.getDeadline())
                        .status("DRAFT")
                        .createdBy(managerId)
                        .build();
                kpiRepository.save(newKpi);
            }
        }

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("IMPORT_KPI")
                .description("Nạp KPI hàng loạt cho kỳ " + request.getTargetPeriod() + " (Trạng thái: DRAFT)")
                .createdBy(managerId)
                .build());
    }

    @Override
    @Transactional
    public void lockKpis(String periodType, String targetPeriod, Long managerId) {
        kpiRepository.lockKpisByPeriod(periodType, targetPeriod);

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("LOCK_KPI")
                .description("Chốt và Ban hành KPI toàn đội cho kỳ " + targetPeriod)
                .createdBy(managerId)
                .build());
    }

    @Override
    @Transactional
    public void reviseKpi(Long id, KpiReviseRequest request, Long managerId) {
        CrmSalesKpi kpi = kpiRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy KPI"));
        if (request.getDeadline() != null && request.getDeadline().isBefore(LocalDate.now())) {
            throw new RuntimeException("Lỗi: Không được đề xuất Hạn chót KPI ở trong quá khứ!");
        }
        if (!"LOCKED".equals(kpi.getStatus())) {
            throw new RuntimeException("Chỉ có thể yêu cầu điều chỉnh khi KPI đang ở trạng thái ĐÃ CHỐT (LOCKED).");
        }
        if (request.getReason() == null || request.getReason().trim().isEmpty()) {
            throw new RuntimeException("Bắt buộc phải nhập lý do điều chỉnh để Sale đối chiếu.");
        }

        kpi.setProposedTargetLeads(request.getTargetLeads());
        kpi.setProposedTargetRevenue(request.getTargetRevenue());
        kpi.setProposedDeadline(request.getDeadline());
        kpi.setReviseReason(request.getReason());
        kpi.setStatus("PENDING_APPROVAL");

        kpiRepository.save(kpi);

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("PROPOSE_KPI_REVISION")
                .description("Sếp yêu cầu điều chỉnh KPI. Lý do: " + request.getReason())
                .targetUserId(kpi.getSalesId())
                .createdBy(managerId)
                .build());
    }

    @Transactional
    public void approveKpiRevision(Long kpiId, Long saleId) {
        CrmSalesKpi kpi = kpiRepository.findById(kpiId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy KPI"));

        if (!kpi.getSalesId().equals(saleId)) {
            throw new RuntimeException("Bạn không có quyền duyệt KPI của người khác.");
        }

        kpi.setTargetLeads(kpi.getProposedTargetLeads());
        kpi.setTargetRevenue(kpi.getProposedTargetRevenue());
        kpi.setDeadline(kpi.getProposedDeadline());

        kpi.setProposedTargetLeads(null);
        kpi.setProposedTargetRevenue(null);
        kpi.setProposedDeadline(null);
        kpi.setReviseReason(null);
        kpi.setStatus("LOCKED");

        kpiRepository.save(kpi);

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("APPROVE_KPI_REVISION")
                .description("Sale đã CHẤP NHẬN yêu cầu điều chỉnh KPI.")
                .targetUserId(saleId)
                .createdBy(saleId)
                .build());
    }

    @Transactional
    public void rejectKpiRevision(Long kpiId, Long saleId) {
        CrmSalesKpi kpi = kpiRepository.findById(kpiId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy KPI"));

        kpi.setProposedTargetLeads(null);
        kpi.setProposedTargetRevenue(null);
        kpi.setProposedDeadline(null);
        kpi.setReviseReason(null);
        kpi.setStatus("LOCKED");

        kpiRepository.save(kpi);

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("REJECT_KPI_REVISION")
                .description("Sale đã TỪ CHỐI yêu cầu điều chỉnh KPI.")
                .targetUserId(saleId)
                .createdBy(saleId)
                .build());
    }

    // 🌟 THAY ĐỔI 1: GỬI OTP XUẤT EXCEL BẰNG FACADE (ĐÃ CHUẨN HÓA PAYLOAD)
    @Override
    @Transactional
    public void requestExportOtp(User user) {
        String otp = String.format("%06d", new java.util.Random().nextInt(999999));

        VerificationCode vCode = VerificationCode.builder()
                .identifier(user.getEmail())
                .channel(VerificationChannel.EMAIL)
                .purpose(VerificationCode.VerificationPurpose.EXPORT_EXCEL)
                .code(otp)
                .expiryTime(LocalDateTime.now().plusMinutes(5))
                .attemptCount(0)
                .isUsed(false)
                .build();
        verificationCodeRepository.save(vCode);

        // 🔥 DÙNG PAYLOAD CHUẨN THAY CHO MAP
        NotificationPayloads.OtpPayload payload = new NotificationPayloads.OtpPayload(
                user.getFullName(),
                otp
        );

        notificationFacadeService.sendNotification(
                user.getId(),
                "🔒 Mã xác nhận xuất dữ liệu CRM",
                "Mã xác nhận của bạn để xuất dữ liệu CRM là: " + otp + ". Lưu ý: Mã này chỉ có hiệu lực trong vòng 5 phút.",
                null,
                NotificationType.ADMIN_EXPORT_DATA_OTP, // 🔥 ĐÃ SỬA: Dùng đúng Enum Xuất dữ liệu
                NotificationChannel.EMAIL_ONLY,
                payload // 🔥 ĐÃ SỬA: Truyền object
        );

        System.out.println("🚨 [DEV-MODE] MÃ OTP XUẤT EXCEL CHO " + user.getEmail() + " LÀ: " + otp);

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("REQUEST_EXPORT_OTP")
                .description("Yêu cầu mã OTP xuất dữ liệu Khách Rớt.")
                .createdBy(user.getId())
                .build());
    }

    @Override
    @Transactional
    public List<LostLeadExportResponse> verifyAndExportLostLeads(LocalDateTime startDate, LocalDateTime endDate, String otp, User user) {

        VerificationCode vCode = verificationCodeRepository
                .findTopByIdentifierAndPurposeAndIsUsedFalseOrderByCreatedAtDesc(user.getEmail(), VerificationCode.VerificationPurpose.EXPORT_EXCEL)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mã xác nhận hoặc mã đã được sử dụng."));

        if (vCode.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã xác nhận đã hết hạn. Vui lòng lấy mã mới.");
        }
        if (vCode.getAttemptCount() >= 5) {
            throw new RuntimeException("Bạn đã nhập sai quá nhiều lần. Vui lòng lấy mã mới.");
        }
        if (!vCode.getCode().equals(otp)) {
            vCode.setAttemptCount(vCode.getAttemptCount() + 1);
            verificationCodeRepository.save(vCode);
            throw new RuntimeException("Mã xác nhận không chính xác.");
        }

        vCode.setIsUsed(true);
        verificationCodeRepository.save(vCode);

        List<CrmLead> lostLeads = crmLeadRepository.findLostLeadsByDateRange(startDate, endDate);

        Map<Long, String> reasonMap = lostReasonRepository.findAll().stream()
                .collect(Collectors.toMap(CrmLostReason::getId, CrmLostReason::getReasonText));

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("EXPORT_LOST_LEADS")
                .description("Xác thực OTP thành công. Xuất " + lostLeads.size() + " khách Rớt.")
                .createdBy(user.getId())
                .build());

        return lostLeads.stream().map(lead -> {
            String name = lead.getFullName() != null ? lead.getFullName() :
                    (lead.getStudentId() != null ? "Khách ID #" + lead.getStudentId() : "Chưa rõ tên");

            String phone = lead.getPhone() != null ? lead.getPhone() : "Chưa cập nhật";

            String reasonText = lead.getLostReasonId() != null
                    ? reasonMap.getOrDefault(lead.getLostReasonId(), "Lý do đã bị xóa khỏi hệ thống")
                    : "Không ghi rõ lý do";

            return LostLeadExportResponse.builder()
                    .studentName(name)
                    .phone(phone)
                    .utmSource(lead.getUtmSource())
                    .expectedRevenue(lead.getExpectedRevenue())
                    .lostDate(lead.getUpdatedAt())
                    .lostReason(reasonText)
                    .assigneeName(lead.getAssignedTo() != null ? "Sale ID #" + lead.getAssignedTo() : "Chưa có")
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LostReasonStatResponse> getLostReasonStats(LocalDateTime startDate, LocalDateTime endDate) {
        List<Object[]> results = crmLeadRepository.countLostLeadsByReason(startDate, endDate);

        long totalLost = results.stream().mapToLong(r -> (Long) r[1]).sum();
        if (totalLost == 0) return java.util.Collections.emptyList();

        Map<Long, String> reasonMap = lostReasonRepository.findAll().stream()
                .collect(Collectors.toMap(CrmLostReason::getId, CrmLostReason::getReasonText));

        return results.stream().map(row -> {
                    Long reasonId = (Long) row[0];
                    Long count = (Long) row[1];

                    String reasonName = reasonId != null
                            ? reasonMap.getOrDefault(reasonId, "Lý do #" + reasonId)
                            : "Khác (Không chọn lý do)";

                    return LostReasonStatResponse.builder()
                            .reasonId(reasonId)
                            .reasonName(reasonName)
                            .count(count)
                            .percentage(Math.round((count * 100.0 / totalLost) * 10.0) / 10.0)
                            .build();
                })
                .sorted((a, b) -> b.getCount().compareTo(a.getCount()))
                .collect(Collectors.toList());
    }

    // Đừng quên Inject CrmAuditLogService vào Constructor nhé
// private final CrmAuditLogService crmAuditLogService;

    @Override
    @Transactional(readOnly = true)
    public List<WonLeadExportResponse> exportWonLeadsForAudit(LocalDateTime startDate, LocalDateTime endDate, String otp, User user) {
        VerificationCode vCode = verificationCodeRepository
                .findTopByIdentifierAndPurposeAndIsUsedFalseOrderByCreatedAtDesc(user.getEmail(), VerificationCode.VerificationPurpose.EXPORT_EXCEL)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mã xác nhận hoặc mã đã được sử dụng."));

        if (vCode.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã xác nhận đã hết hạn. Vui lòng lấy mã mới.");
        }
        if (vCode.getAttemptCount() >= 5) {
            throw new RuntimeException("Bạn đã nhập sai quá nhiều lần. Vui lòng lấy mã mới.");
        }
        if (!vCode.getCode().equals(otp)) {
            vCode.setAttemptCount(vCode.getAttemptCount() + 1);
            verificationCodeRepository.save(vCode); // 🚨 Lưu ý ở đây
            throw new RuntimeException("Mã xác nhận không chính xác.");
        }

        vCode.setIsUsed(true);
        verificationCodeRepository.save(vCode); // 🚨 Và ở đây nữa

        List<CrmLead> wonLeads = crmLeadRepository.findWonLeadsByDateRange(startDate, endDate);

        // 🌟 Gọi qua Service để chạy Transaction REQUIRES_NEW
        crmAuditLogService.logActionRequiresNew(CrmAuditLog.builder()
                .actionType("EXPORT_FINANCE_AUDIT")
                .description("Kế toán/Quản lý xuất file đối soát doanh thu cho " + wonLeads.size() + " khách chốt thành công.")
                .createdBy(user.getId())
                .build());

        return wonLeads.stream().map(lead -> {
            String name = lead.getFullName() != null ? lead.getFullName() :
                    (lead.getStudentId() != null ? "Khách ID #" + lead.getStudentId() : "Chưa rõ tên");

            String phone = lead.getPhone() != null ? lead.getPhone() : "N/A";

            return WonLeadExportResponse.builder()
                    .leadId(lead.getId())
                    .studentName(name)
                    .phone(phone)
                    .saleId(lead.getAssignedTo())
                    .actualRevenue(lead.getActualRevenue())
                    .transactionCode(lead.getTransactionCode())
                    .closingDate(lead.getExpectedClosingDate())
                    .utmSource(lead.getUtmSource())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PipelineStaffStatResponse getPipelineStaffStats(Long pipelineId) {
        String pipelineName = crmPipelineRepository.findById(pipelineId)
                .map(CrmPipeline::getName).orElse("Luồng không xác định");

        List<CrmSalePipelineConfig> configs = pipelineConfigRepository.findByPipelineId(pipelineId);
        int totalCapacity = 0;
        int currentTotalLeads = 0;

        List<PipelineStaffStatResponse.StaffPipelineDetail> staffDetails = configs.stream().map(config -> {
            int currentLeads = crmLeadRepository.countActiveLeadsForSaleInPipeline(config.getUserId(), pipelineId);
            String staffName = userRepository.findById(config.getUserId())
                    .map(User::getFullName).orElse("Nhân viên #" + config.getUserId());

            CrmSaleProfile profile = saleProfileRepository.findByUserId(config.getUserId()).orElse(null);
            boolean isAutoReceive = profile != null && profile.getIsAutoReceive();

            return PipelineStaffStatResponse.StaffPipelineDetail.builder()
                    .userId(config.getUserId())
                    .staffName(staffName)
                    .maxCapacity(config.getMaxCapacity())
                    .currentLeads(currentLeads)
                    .isActive(isAutoReceive)
                    .build();
        }).collect(Collectors.toList());

        for (PipelineStaffStatResponse.StaffPipelineDetail detail : staffDetails) {
            totalCapacity += detail.getMaxCapacity();
            currentTotalLeads += detail.getCurrentLeads();
        }

        return PipelineStaffStatResponse.builder()
                .pipelineId(pipelineId)
                .pipelineName(pipelineName)
                .totalSales(staffDetails.size())
                .totalCapacity(totalCapacity)
                .currentTotalLeads(currentTotalLeads)
                .staffDetails(staffDetails)
                .build();
    }

    @Override
    @Transactional
    public void cancelKpiRevision(Long kpiId, Long managerId) {
        CrmSalesKpi kpi = kpiRepository.findById(kpiId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy KPI"));

        if (!"PENDING_APPROVAL".equals(kpi.getStatus())) {
            throw new RuntimeException("Chỉ có thể thu hồi khi KPI đang ở trạng thái Chờ Sale Duyệt.");
        }

        kpi.setProposedTargetLeads(null);
        kpi.setProposedTargetRevenue(null);
        kpi.setProposedDeadline(null);
        kpi.setReviseReason(null);
        kpi.setStatus("LOCKED");

        kpiRepository.save(kpi);

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("CANCEL_KPI_REVISION")
                .description("Quản lý đã thu hồi yêu cầu thay đổi KPI.")
                .targetUserId(kpi.getSalesId())
                .createdBy(managerId)
                .build());
    }

    // 🌟 THAY ĐỔI 2: GỬI LỜI MỜI SALE BẰNG FACADE (ĐÃ CHUẨN HÓA PAYLOAD)
    @Override
    @Transactional
    public void requestAddSaleOtp(SaleInviteRequest request, Long adminId) {
        User targetUser = userRepository.findUserByEmailOrPhone(request.getEmailOrPhone())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản nhân viên này trong hệ thống."));

        if (saleProfileRepository.existsByUserId(targetUser.getId())) {
            throw new RuntimeException("Nhân viên này đã nằm trong danh sách Đội Sale CRM!");
        }

        String otp = String.format("%06d", new java.util.Random().nextInt(999999));

        VerificationCode vCode = VerificationCode.builder()
                .identifier(targetUser.getEmail())
                .channel(VerificationChannel.EMAIL)
                .purpose(VerificationCode.VerificationPurpose.ADD_SALE_MEMBER)
                .code(otp)
                .expiryTime(LocalDateTime.now().plusMinutes(15))
                .attemptCount(0)
                .isUsed(false)
                .build();
        verificationCodeRepository.save(vCode);

        // 🔥 DÙNG PAYLOAD CHUẨN THAY CHO MAP
        NotificationPayloads.OtpPayload payload = new NotificationPayloads.OtpPayload(
                targetUser.getFullName(),
                otp
        );

        notificationFacadeService.sendNotification(
                targetUser.getId(),
                "[Goalin CRM] Lời mời tham gia Đội Sale",
                "Bạn vừa được Quản lý mời tham gia vào bộ phận Sale. Mã OTP xác nhận của bạn là: " + otp,
                null,
                NotificationType.CRM_SALE_INVITATION_OTP, // 🔥 ĐÃ SỬA: Dùng đúng Enum CRM
                NotificationChannel.EMAIL_ONLY,
                payload // 🔥 ĐÃ SỬA: Truyền object
        );

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("INVITE_SALE")
                .description("Gửi yêu cầu OTP để thêm nhân viên " + targetUser.getEmail() + " vào đội Sale.")
                .createdBy(adminId)
                .build());
    }

    @Override
    @Transactional
    public void verifyAndCreateSaleProfile(SaleVerifyRequest request, Long adminId) {
        User targetUser = userRepository.findUserByEmailOrPhone(request.getEmailOrPhone())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản nhân viên."));

        if (saleProfileRepository.existsByUserId(targetUser.getId())) {
            throw new RuntimeException("Nhân viên này đã là Sale rồi.");
        }

        VerificationCode vCode = verificationCodeRepository
                .findTopByIdentifierAndPurposeAndIsUsedFalseOrderByCreatedAtDesc(
                        targetUser.getEmail(), VerificationCode.VerificationPurpose.ADD_SALE_MEMBER)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mã xác nhận hoặc mã đã bị hủy."));

        if (vCode.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã xác nhận đã hết hạn.");
        }
        if (vCode.getAttemptCount() >= 5) {
            throw new RuntimeException("Đã nhập sai quá 5 lần. Yêu cầu gửi lại mã mới.");
        }
        if (!vCode.getCode().equals(request.getOtpCode())) {
            vCode.setAttemptCount(vCode.getAttemptCount() + 1);
            verificationCodeRepository.save(vCode);
            throw new RuntimeException("Mã xác nhận không chính xác.");
        }

        vCode.setIsUsed(true);
        verificationCodeRepository.save(vCode);

        Role saleRole = roleRepository.findByName("SALE")
                .orElseThrow(() -> new RuntimeException("Lỗi hệ thống: Chưa định nghĩa quyền SALE trong Database."));

        if (!targetUser.getRoles().contains(saleRole)) {
            targetUser.getRoles().add(saleRole);
            userRepository.save(targetUser);
        }

        CrmSaleProfile newProfile = CrmSaleProfile.builder()
                .userId(targetUser.getId())
                .maxLeadsCapacity(10)
                .currentLeadsCount(0)
                .isAutoReceive(false)
                .build();
        saleProfileRepository.save(newProfile);

        NotificationPayloads.SystemAlertPayload payload = new NotificationPayloads.SystemAlertPayload(
                targetUser.getFullName(),
                "Tài khoản của bạn đã được cấu hình cấp quyền Sale thành công. Hãy bắt đầu nhận số thôi nào!",
                "/crm/workspace"
        );

        // Bắn chuông Web bằng Enum SYSTEM
        notificationFacadeService.sendNotification(
                targetUser.getId(),
                "🎉 Chào mừng đến với đội Sale!",
                "Tài khoản của bạn đã được cấu hình cấp quyền Sale thành công. Hãy bắt đầu nhận số thôi nào!",
                "/crm/workspace",
                NotificationType.SYSTEM,
                NotificationChannel.WEB_ONLY,
                payload // 🔥 ĐÃ SỬA: Truyền object payload vào đây
        );


        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("ADD_SALE_MEMBER")
                .description("Xác thực OTP thành công. Đã cấp quyền và khởi tạo cấu hình Sale cho nhân viên #" + targetUser.getId())
                .targetUserId(targetUser.getId())
                .createdBy(adminId)
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeadListResponse> getActiveLeadsForReassign(Long userId) {
        return crmLeadRepository.findActiveLeadsForReassign(userId).stream().map(lead -> {
            String name = lead.getFullName() != null ? lead.getFullName() : "Khách ID #" + lead.getId();

            return LeadListResponse.builder()
                    .id(lead.getId())
                    .studentId(lead.getStudentId())
                    .stageId(lead.getStageId())
                    .expectedRevenue(lead.getExpectedRevenue())
                    .assignedTo(lead.getAssignedTo())
                    .utmSource(lead.getUtmSource())
                    .createdAt(lead.getCreatedAt())
                    .studentName(name)
                    .phone(lead.getPhone())
                    .pipelineId(lead.getPipelineId()) // 🌟 Ném pipelineId về để Frontend gom nhóm
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void syncAllSalesCapacity() {
        // 1. Lấy tất cả Sale trong công ty
        List<CrmSaleProfile> allProfiles = saleProfileRepository.findAll();

        for (CrmSaleProfile profile : allProfiles) {
            // Lấy danh sách các luồng (pipeline) mà Sale này đang tham gia
            List<CrmSalePipelineConfig> configs = pipelineConfigRepository.findByUserId(profile.getUserId());
            java.util.Set<Long> pipelineIds = configs.stream()
                    .map(CrmSalePipelineConfig::getPipelineId)
                    .collect(Collectors.toSet());

            int realActiveCount = 0;
            if (!pipelineIds.isEmpty()) {
                // 2. Đếm số khách ĐANG CHĂM (Bỏ qua những khách đã Won/Lost)
                realActiveCount = crmLeadRepository.countActiveLeadsInPipelines(profile.getUserId(), pipelineIds);
            }

            // 3. Cập nhật lại thanh sức chứa chuẩn
            profile.setCurrentLeadsCount(realActiveCount);
            saleProfileRepository.save(profile);
        }
    }
    @Override
    @Transactional(readOnly = true)
    public List<NoRoleUserResponse> getUsersWithoutCrmRole() {
        // Lấy tất cả user đang ACTIVE
        List<User> activeUsers = userRepository.findByStatus((UserStatus.ACTIVE));

        return activeUsers.stream()
                .filter(u -> {
                    // Lọc ra những người CHƯA CÓ quyền SALE hoặc OFFICE_STAFF
                    boolean hasCrmRole = u.getRoles().stream()
                            .anyMatch(r -> r.getName().equals("SALE") || r.getName().equals("OFFICE_STAFF"));
                    return !hasCrmRole;
                })
                .map(u -> NoRoleUserResponse.builder()
                        .id(u.getId())
                        .fullName(u.getFullName()) // Tùy Entity User của bạn
                        .email(u.getEmail())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void assignRoles(RoleAssignRequest request, Long adminId) {
        if (request.getUserIds() == null || request.getUserIds().isEmpty()) {
            throw new RuntimeException("Chưa chọn người dùng nào.");
        }

        Role targetRole = roleRepository.findByName(request.getRoleName().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Lỗi: Quyền '" + request.getRoleName() + "' không tồn tại trong hệ thống."));

        List<User> users = userRepository.findAllById(request.getUserIds());

        for (User user : users) {
            // 1. Cấp quyền
            if (!user.getRoles().contains(targetRole)) {
                user.getRoles().add(targetRole);
            }

            // 2. Logic Sinh Tử: Khởi tạo CrmSaleProfile nếu chưa có
            if (!saleProfileRepository.existsByUserId(user.getId())) {
                CrmSaleProfile newProfile = CrmSaleProfile.builder()
                        .userId(user.getId())
                        .maxLeadsCapacity(10) // Mặc định 10
                        .currentLeadsCount(0)
                        .isAutoReceive(false)
                        .build();
                saleProfileRepository.save(newProfile);
            }

            // 3. Ghi vết Audit Log
            auditLogRepository.save(CrmAuditLog.builder()
                    .actionType("ASSIGN_ROLE")
                    .description("Cấp quyền " + request.getRoleName() + " cho User #" + user.getId())
                    .targetUserId(user.getId())
                    .createdBy(adminId)
                    .build());
        }

        userRepository.saveAll(users);
    }
    // --- 1. Lọc thông minh (Backend lọc sẵn top 20 để UI không bị sập) ---
    @Override
    @Transactional(readOnly = true)
    public List<NoRoleUserResponse> searchUsersWithoutCrmRole(String keyword) {
        String lowerKeyword = keyword.toLowerCase();
        List<User> activeUsers = userRepository.findByStatus(UserStatus.ACTIVE);

        return activeUsers.stream()
                // Lọc người chưa có quyền CRM
                .filter(u -> u.getRoles().stream().noneMatch(r -> r.getName().equals("SALE") || r.getName().equals("OFFICE_STAFF")))
                // Khớp từ khóa
                .filter(u ->
                        (u.getEmail() != null && u.getEmail().toLowerCase().contains(lowerKeyword)) ||
                                (u.getFullName() != null && u.getFullName().toLowerCase().contains(lowerKeyword))
                )
                .limit(20) // 🌟 TRÁNH SẬP RAM TRÌNH DUYỆT: Giới hạn 20 người sát nhất
                .map(u -> NoRoleUserResponse.builder()
                        .id(u.getId())
                        .fullName(u.getFullName())
                        .email(u.getEmail())
                        .build())
                .collect(Collectors.toList());
    }

    // --- 2. Bật tắt luật ---
    @Override
    public List<CrmRoleAutomationRule> getAutomationRules() {
        return crmRoleAutomationRuleRepository.findAll();
    }

    @Override
    @Transactional
    public void toggleAutomationRule(Long ruleId, Boolean isActive, Long adminId) {
        CrmRoleAutomationRule rule = crmRoleAutomationRuleRepository.findById(ruleId).orElseThrow();
        rule.setIsActive(isActive);
        crmRoleAutomationRuleRepository.save(rule);
    }

    // --- 3. ĐỘNG CƠ TỰ ĐỘNG HÓA CHẠY NGẦM MỖI PHÚT ---
    @org.springframework.scheduling.annotation.Scheduled(fixedDelay = 60000) // Chạy mỗi 1 phút
    @Transactional
    public void executeRoleAutomationRules() {
        List<CrmRoleAutomationRule> rules = crmRoleAutomationRuleRepository.findByIsActiveTrue();
        if (rules.isEmpty()) return;

        // Chỉ quét 100 user mới nhất chưa có quyền để tránh nặng DB
        List<User> pendingUsers = userRepository.findByStatus(UserStatus.ACTIVE).stream()
                .filter(u -> u.getRoles().stream().noneMatch(r -> r.getName().equals("SALE") || r.getName().equals("OFFICE_STAFF")))
                .sorted(java.util.Comparator.comparing(User::getId).reversed())
                .limit(100)
                .collect(Collectors.toList());

        boolean hasChanges = false;

        for (User user : pendingUsers) {
            for (CrmRoleAutomationRule rule : rules) {
                if ("EMAIL_DOMAIN".equals(rule.getConditionType()) && user.getEmail() != null) {
                    if (user.getEmail().toLowerCase().endsWith(rule.getConditionValue().toLowerCase())) {

                        Role targetRole = roleRepository.findByName(rule.getAssignRoleName()).orElse(null);
                        if (targetRole != null && !user.getRoles().contains(targetRole)) {
                            // 1. Cấp quyền
                            user.getRoles().add(targetRole);

                            // 2. Khởi tạo Profile bắt buộc
                            if (!saleProfileRepository.existsByUserId(user.getId())) {
                                CrmSaleProfile newProfile = CrmSaleProfile.builder()
                                        .userId(user.getId())
                                        .maxLeadsCapacity(10)
                                        .currentLeadsCount(0)
                                        .isAutoReceive(false)
                                        .build();
                                saleProfileRepository.save(newProfile);
                            }

                            // 3. Ghi vết
                            auditLogRepository.save(CrmAuditLog.builder()
                                    .actionType("AUTO_ASSIGN_ROLE")
                                    .description("Hệ thống tự động gán quyền " + targetRole.getName() + " theo luật: " + rule.getRuleName())
                                    .targetUserId(user.getId())
                                    .createdBy(null)
                                    .build());

                            hasChanges = true;
                            break; // Xong 1 user thì qua người tiếp theo
                        }
                    }
                }
            }
        }

        if (hasChanges) userRepository.saveAll(pendingUsers);
    }
}