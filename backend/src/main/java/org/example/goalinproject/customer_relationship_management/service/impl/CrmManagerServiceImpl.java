package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.CrmAuditLog;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.entity.CrmSaleProfile;
import org.example.goalinproject.entity.CrmSalesKpi;
import org.example.goalinproject.repository.CrmAuditLogRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.example.goalinproject.repository.CrmSaleProfileRepository;
import org.example.goalinproject.repository.CrmSalesKpiRepository;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.customer_relationship_management.service.CrmManagerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmManagerServiceImpl implements CrmManagerService {

    private final CrmSaleProfileRepository saleProfileRepository;
    private final CrmSalesKpiRepository kpiRepository;
    private final CrmLeadRepository crmLeadRepository;
    private final CrmAuditLogRepository auditLogRepository;

    @Override
    @Transactional(readOnly = true)
    public List<StaffStatusResponse> getAllStaffStatus() {
        List<CrmSaleProfile> profiles = saleProfileRepository.findAll();

        return profiles.stream().map(profile -> StaffStatusResponse.builder()
                .userId(profile.getUserId())
                .maxLeadsCapacity(profile.getMaxLeadsCapacity())
                .currentLeadsCount(profile.getCurrentLeadsCount())
                .isAutoReceive(profile.getIsAutoReceive())
                .allowedPipelineIds(profile.getAllowedPipelineIds()) // 🌟 THÊM DÒNG NÀY LÀ XONG
                .build()
        ).collect(Collectors.toList());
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
    @Transactional
    public void updateAllowedPipelines(Long userId, Set<Long> pipelineIds, Long managerId) {
        CrmSaleProfile profile = saleProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Sale"));

        profile.setAllowedPipelineIds(pipelineIds);
        saleProfileRepository.save(profile);

        // 🌟 GHI LOG (Tuỳ chọn)
        auditLogRepository.save(CrmAuditLog.builder()
                .actionType("ASSIGN_PIPELINE")
                .description("Cập nhật danh sách luồng được phép phân công.")
                .targetUserId(userId)
                .createdBy(managerId)
                .build());
    }
}
