package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.disc.enums.VerificationChannel;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.customer_relationship_management.service.CrmManagerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmManagerServiceImpl implements CrmManagerService {

    private final CrmSaleProfileRepository saleProfileRepository;
    private final CrmSalesKpiRepository kpiRepository;
    private final CrmLeadRepository crmLeadRepository;
    private final CrmAuditLogRepository auditLogRepository;
    private final VerificationCodeRepository verificationCodeRepository;
    private final EmailService emailService;
    private final CrmLostReasonRepository lostReasonRepository;
    private final CrmSalePipelineConfigRepository pipelineConfigRepository;
    private final CrmPipelineRepository crmPipelineRepository;
    private final UserRepository userRepository; // Để lấy tên Sale


    @Override
    @Transactional(readOnly = true)
    public List<StaffStatusResponse> getAllStaffStatus() {
        List<CrmSaleProfile> profiles = saleProfileRepository.findAll();

        return profiles.stream().map(profile -> {
            // Lấy danh sách cấu hình luồng thực tế của Sale này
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
                    .pipelineConfigs(pipelineConfigs) // Gắn vào đây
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

        // 🌟 GHI LOG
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

        // Ghi Log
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
        CrmSaleProfile newAssigneeProfile = saleProfileRepository.findByUserId(newAssigneeId)
                .orElseThrow(() -> new RuntimeException("Người nhận không hợp lệ"));

        int transferredCount = 0;

        for (CrmLead lead : leads) {
            Long oldAssigneeId = lead.getAssignedTo();

            if (oldAssigneeId != null && !oldAssigneeId.equals(newAssigneeId)) {
                // Trừ số lượng người cũ
                saleProfileRepository.findByUserId(oldAssigneeId).ifPresent(oldProfile -> {
                    if (oldProfile.getCurrentLeadsCount() > 0) {
                        oldProfile.setCurrentLeadsCount(oldProfile.getCurrentLeadsCount() - 1);
                        saleProfileRepository.save(oldProfile);
                    }
                });

                // Chuyển sang người mới
                lead.setAssignedTo(newAssigneeId);
                lead.setSlaDeadline(LocalDateTime.now().plusHours(4));
                transferredCount++;

                // 🌟 GHI LOG ĐIỀU CHUYỂN
                auditLogRepository.save(CrmAuditLog.builder()
                        .actionType("REASSIGN_LEAD")
                        .description("Rút Lead từ Sale #" + oldAssigneeId + " chuyển cho Sale #" + newAssigneeId)
                        .targetUserId(oldAssigneeId)
                        .targetLeadId(lead.getId())
                        .createdBy(managerId)
                        .build());
            }
        }

        newAssigneeProfile.setCurrentLeadsCount(newAssigneeProfile.getCurrentLeadsCount() + transferredCount);
        crmLeadRepository.saveAll(leads);
        saleProfileRepository.save(newAssigneeProfile);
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
                        .deadline(kpi.getDeadline()) // Map luôn deadline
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
        // Tránh tạo trùng KPI cho 1 người trong cùng 1 kỳ
        if (kpiRepository.findBySalesIdAndPeriodTypeAndTargetPeriod(request.getSalesId(), request.getPeriodType(), request.getTargetPeriod()).isPresent()) {
            throw new RuntimeException("Nhân viên này đã được giao KPI cho kỳ " + request.getTargetPeriod());
        }

        CrmSalesKpi kpi = CrmSalesKpi.builder()
                .salesId(request.getSalesId())
                .periodType(request.getPeriodType())
                .targetPeriod(request.getTargetPeriod())
                .targetLeads(request.getTargetLeads())
                .targetRevenue(request.getTargetRevenue())
                .deadline(request.getDeadline()) // 🌟 Lưu hạn chót
                .createdBy(managerId)
                .build();

        Long newKpiId = kpiRepository.save(kpi).getId();

        // 🌟 GHI LOG THÔNG MINH THEO TỪNG KỲ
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

        // 🌟 GHI LOG SỬA KPI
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

        // 🌟 Lấy danh sách cấu hình luồng CŨ từ bảng config mới tạo
        List<CrmSalePipelineConfig> oldConfigs = pipelineConfigRepository.findByUserId(userId);

        java.util.Set<Long> oldPipelineIds = oldConfigs.stream()
                .map(CrmSalePipelineConfig::getPipelineId)
                .collect(Collectors.toSet());

        // Tìm các luồng bị gỡ (Có trong mảng cũ nhưng không có trong mảng mới)
        java.util.Set<Long> revokedPipelines = oldPipelineIds.stream()
                .filter(id -> !newPipelineIds.contains(id))
                .collect(Collectors.toSet());

        if (revokedPipelines.isEmpty()) {
            return RevocationAnalyzeResponse.builder()
                    .hasRevokedPipelines(false)
                    .affectedLeadsCount(0)
                    .build();
        }

        // Đếm số khách hàng đang chăm trong các luồng bị gỡ
        int affectedCount = crmLeadRepository.countActiveLeadsInPipelines(userId, revokedPipelines);

        return RevocationAnalyzeResponse.builder()
                .hasRevokedPipelines(true)
                .affectedLeadsCount(affectedCount)
                .build();
    }

    @Override
    @Transactional
    public void updateAllowedPipelines(Long userId, PipelineAssignRequest request, Long managerId) {
        // Lấy danh sách ID luồng mới Sếp gửi lên
        Set<Long> newPipelineIds = request.getPipelines().stream()
                .map(PipelineAssignRequest.PipelineConfigDto::getPipelineId)
                .collect(Collectors.toSet());

        // Lấy danh sách cấu hình cũ trong DB
        List<CrmSalePipelineConfig> oldConfigs = pipelineConfigRepository.findByUserId(userId);
        Set<Long> oldPipelineIds = oldConfigs.stream().map(CrmSalePipelineConfig::getPipelineId).collect(Collectors.toSet());

        // 1. TÌM CÁC LUỒNG BỊ GỠ BỎ (Để xử lý Dangling Action)
        Set<Long> revokedPipelines = oldPipelineIds.stream()
                .filter(id -> !newPipelineIds.contains(id))
                .collect(Collectors.toSet());

        if (!revokedPipelines.isEmpty() && request.getDanglingAction() != null) {
            String action = request.getDanglingAction();
            if ("RETURN_TO_POOL".equals(action)) {
                crmLeadRepository.returnLeadsToPoolInPipelines(userId, revokedPipelines);
            } else if ("REASSIGN".equals(action) && request.getNewAssigneeId() != null) {
                crmLeadRepository.reassignLeadsInPipelines(userId, request.getNewAssigneeId(), revokedPipelines);
            }
        }

        // 2. CẬP NHẬT HOẶC TẠO MỚI CẤU HÌNH CHO TỪNG LUỒNG
        for (PipelineAssignRequest.PipelineConfigDto dto : request.getPipelines()) {
            CrmSalePipelineConfig config = pipelineConfigRepository.findByUserIdAndPipelineId(userId, dto.getPipelineId())
                    .orElse(CrmSalePipelineConfig.builder()
                            .userId(userId)
                            .pipelineId(dto.getPipelineId())
                            .isActive(true)
                            .build());

            // Cập nhật sức chứa
            config.setMaxCapacity(dto.getMaxCapacity() != null ? dto.getMaxCapacity() : 10); // Mặc định 10 nếu quên
            pipelineConfigRepository.save(config);
        }

        // 3. XÓA BỎ CÁC CẤU HÌNH LUỒNG KHÔNG CÒN ĐƯỢC GÁN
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
                // NẾU ĐÃ KHÓA THÌ KHÔNG ĐƯỢC GHI ĐÈ BẰNG EXCEL NỮA
                if ("LOCKED".equals(existingKpi.getStatus())) {
                    throw new RuntimeException("KPI của nhân viên #" + item.getSalesId() + " đã bị khóa, không thể ghi đè.");
                }
                // Nếu đang DRAFT thì ghi đè
                existingKpi.setTargetLeads(item.getTargetLeads());
                existingKpi.setTargetRevenue(item.getTargetRevenue());
                existingKpi.setDeadline(item.getDeadline());
                kpiRepository.save(existingKpi);
            } else {
                // Tạo mới DRAFT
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

        if (!"LOCKED".equals(kpi.getStatus())) {
            throw new RuntimeException("Chỉ có thể yêu cầu điều chỉnh khi KPI đang ở trạng thái ĐÃ CHỐT (LOCKED).");
        }
        if (request.getReason() == null || request.getReason().trim().isEmpty()) {
            throw new RuntimeException("Bắt buộc phải nhập lý do điều chỉnh để Sale đối chiếu.");
        }

        // 🌟 KHÔNG GHI ĐÈ SỐ CŨ. LƯU VÀO CÁC CỘT PROPOSED CHỜ DUYỆT
        kpi.setProposedTargetLeads(request.getTargetLeads());
        kpi.setProposedTargetRevenue(request.getTargetRevenue());
        kpi.setProposedDeadline(request.getDeadline());
        kpi.setReviseReason(request.getReason());
        kpi.setStatus("PENDING_APPROVAL"); // Chuyển trạng thái sang Chờ Sale Duyệt

        kpiRepository.save(kpi);

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("PROPOSE_KPI_REVISION")
                .description("Sếp yêu cầu điều chỉnh KPI. Lý do: " + request.getReason())
                .targetUserId(kpi.getSalesId())
                .createdBy(managerId)
                .build());
    }

    // ==========================================
    // 🌟 2 HÀM DÀNH CHO SALE (Sẽ gọi từ trang Kanban)
    // ==========================================

    @Transactional
    public void approveKpiRevision(Long kpiId, Long saleId) {
        CrmSalesKpi kpi = kpiRepository.findById(kpiId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy KPI"));

        if (!kpi.getSalesId().equals(saleId)) {
            throw new RuntimeException("Bạn không có quyền duyệt KPI của người khác.");
        }

        // Sale đồng ý -> Úp sọt số Proposed lên số Target chính thức
        kpi.setTargetLeads(kpi.getProposedTargetLeads());
        kpi.setTargetRevenue(kpi.getProposedTargetRevenue());
        kpi.setDeadline(kpi.getProposedDeadline());

        // Dọn dẹp cột tạm
        kpi.setProposedTargetLeads(null);
        kpi.setProposedTargetRevenue(null);
        kpi.setProposedDeadline(null);
        kpi.setReviseReason(null);
        kpi.setStatus("LOCKED"); // Khóa lại bình thường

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

        // Sale từ chối -> Xóa số Proposed, giữ nguyên số cũ
        kpi.setProposedTargetLeads(null);
        kpi.setProposedTargetRevenue(null);
        kpi.setProposedDeadline(null);
        kpi.setReviseReason(null);
        kpi.setStatus("LOCKED"); // Trả về như cũ

        kpiRepository.save(kpi);

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("REJECT_KPI_REVISION")
                .description("Sale đã TỪ CHỐI yêu cầu điều chỉnh KPI.")
                .targetUserId(saleId)
                .createdBy(saleId)
                .build());
    }

    @Override
    @Transactional
    public void requestExportOtp(User user) {

        // Sinh mã OTP 6 số
        String otp = String.format("%06d", new java.util.Random().nextInt(999999));

        // 🌟 LƯU VÀO DATABASE BẰNG BẢNG CHUẨN CỦA BÁC
        VerificationCode vCode = VerificationCode.builder()
                .identifier(user.getEmail()) // Hoặc SĐT tùy bác thiết lập
                .channel(VerificationChannel.EMAIL) // Enum của bác
                .purpose(VerificationCode.VerificationPurpose.EXPORT_EXCEL) // Đánh dấu mã này CHỈ ĐỂ XUẤT EXCEL
                .code(otp)
                .expiryTime(LocalDateTime.now().plusMinutes(5)) // Hết hạn sau 5 phút
                .attemptCount(0)
                .isUsed(false)
                .build();
        verificationCodeRepository.save(vCode);

        emailService.sendEmail(user.getEmail(), "Mã xác nhận xuất dữ liệu CRM", "Mã của bạn là: " + otp);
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

        // 🌟 1. TÌM OTP THEO EMAIL VÀ ĐÚNG MỤC ĐÍCH XUẤT EXCEL
        VerificationCode vCode = verificationCodeRepository
                .findTopByIdentifierAndPurposeAndIsUsedFalseOrderByCreatedAtDesc(user.getEmail(), VerificationCode.VerificationPurpose.EXPORT_EXCEL)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mã xác nhận hoặc mã đã được sử dụng."));

        // Kiểm tra hết hạn
        if (vCode.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã xác nhận đã hết hạn. Vui lòng lấy mã mới.");
        }

        // Kiểm tra nhập sai quá 5 lần
        if (vCode.getAttemptCount() >= 5) {
            throw new RuntimeException("Bạn đã nhập sai quá nhiều lần. Vui lòng lấy mã mới.");
        }

        // Kiểm tra tính hợp lệ của mã
        if (!vCode.getCode().equals(otp)) {
            vCode.setAttemptCount(vCode.getAttemptCount() + 1);
            verificationCodeRepository.save(vCode);
            throw new RuntimeException("Mã xác nhận không chính xác.");
        }

        // 🌟 2. ĐÁNH DẤU LÀ ĐÃ SỬ DỤNG
        vCode.setIsUsed(true);
        verificationCodeRepository.save(vCode);

        // 3. Truy xuất dữ liệu (Đoạn này y như cũ)
        List<CrmLead> lostLeads = crmLeadRepository.findLostLeadsByDateRange(startDate, endDate);

        Map<Long, String> reasonMap = lostReasonRepository.findAll().stream()
                .collect(Collectors.toMap(CrmLostReason::getId, CrmLostReason::getReasonText));

        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("EXPORT_LOST_LEADS")
                .description("Xác thực OTP thành công. Xuất " + lostLeads.size() + " khách Rớt.")
                .createdBy(user.getId())
                .build());

        // 5. Mapping sang DTO
        return lostLeads.stream().map(lead -> {
            // 1. Xử lý Tên và SĐT (Lấy từ JSONB customData nếu có, không thì hiển thị ID)
            String name = "Khách ID #" + lead.getStudentId();
            String phone = "Chưa cập nhật";

            if (lead.getCustomData() != null) {
                if (lead.getCustomData().containsKey("name")) name = lead.getCustomData().get("name").toString();
                else if (lead.getCustomData().containsKey("studentName")) name = lead.getCustomData().get("studentName").toString();

                if (lead.getCustomData().containsKey("phone")) phone = lead.getCustomData().get("phone").toString();
            }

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

        // 🌟 Lấy Map danh sách lý do
        Map<Long, String> reasonMap = lostReasonRepository.findAll().stream()
                .collect(Collectors.toMap(CrmLostReason::getId, CrmLostReason::getReasonText));

        return results.stream().map(row -> {
                    Long reasonId = (Long) row[0];
                    Long count = (Long) row[1];

                    // 🌟 Map Text cho Biểu đồ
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
                .sorted((a, b) -> b.getCount().compareTo(a.getCount())) // Giảm dần
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<WonLeadExportResponse> exportWonLeadsForAudit(LocalDateTime startDate, LocalDateTime endDate, String otp, User user) {

        // ======================================================
        // 🌟 BƯỚC 1: XÁC THỰC BẢO MẬT OTP CỦA QUẢN LÝ / KẾ TOÁN
        // ======================================================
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

        // Đánh dấu OTP đã dùng
        vCode.setIsUsed(true);
        verificationCodeRepository.save(vCode);

        // ======================================================
        // 🌟 BƯỚC 2: TRUY XUẤT VÀ XUẤT DỮ LIỆU
        // ======================================================
        List<CrmLead> wonLeads = crmLeadRepository.findWonLeadsByDateRange(startDate, endDate);

        // Ghi Log truy xuất tài chính
        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("EXPORT_FINANCE_AUDIT")
                .description("Kế toán/Quản lý xuất file đối soát doanh thu cho " + wonLeads.size() + " khách chốt thành công.")
                .createdBy(user.getId())
                .build());

        return wonLeads.stream().map(lead -> {
            String name = lead.getStudentId() != null ? "Khách ID #" + lead.getStudentId() : "Chưa rõ tên";
            String phone = "N/A";

            if (lead.getCustomData() != null) {
                if (lead.getCustomData().containsKey("name")) name = lead.getCustomData().get("name").toString();
                else if (lead.getCustomData().containsKey("studentName")) name = lead.getCustomData().get("studentName").toString();
                else if (lead.getCustomData().containsKey("rawName")) name = lead.getCustomData().get("rawName").toString();

                if (lead.getCustomData().containsKey("phone")) phone = lead.getCustomData().get("phone").toString();
                else if (lead.getCustomData().containsKey("rawPhone")) phone = lead.getCustomData().get("rawPhone").toString();
            }

            return WonLeadExportResponse.builder()
                    .leadId(lead.getId())
                    .studentName(name)
                    .phone(phone)
                    .saleId(lead.getAssignedTo())
                    .actualRevenue(lead.getActualRevenue())
                    .transactionCode(lead.getTransactionCode()) // 🌟 MÃ ĐỂ KẾ TOÁN DÒ SAO KÊ
                    .closingDate(lead.getExpectedClosingDate())
                    .utmSource(lead.getUtmSource())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    // 🌟 THÊM HÀM NÀY VÀO ĐỂ LẤY THỐNG KÊ (Nhớ khai báo trong Interface CrmManagerService nhé)
    @Transactional(readOnly = true)
    public PipelineStaffStatResponse getPipelineStaffStats(Long pipelineId) {
        String pipelineName = crmPipelineRepository.findById(pipelineId)
                .map(CrmPipeline::getName).orElse("Luồng không xác định");

        List<CrmSalePipelineConfig> configs = pipelineConfigRepository.findByPipelineId(pipelineId);

        int totalCapacity = 0;
        int currentTotalLeads = 0;

        List<PipelineStaffStatResponse.StaffPipelineDetail> staffDetails = configs.stream().map(config -> {
            // Đếm số khách thực tế Sale này đang ôm ở luồng này
            int currentLeads = crmLeadRepository.countActiveLeadsForSaleInPipeline(config.getUserId(), pipelineId);

            // Lấy tên Sale
            String staffName = userRepository.findById(config.getUserId())
                    .map(User::getFullName).orElse("Nhân viên #" + config.getUserId());

            return PipelineStaffStatResponse.StaffPipelineDetail.builder()
                    .userId(config.getUserId())
                    .staffName(staffName)
                    .maxCapacity(config.getMaxCapacity())
                    .currentLeads(currentLeads)
                    .isActive(config.getIsActive())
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
}