package org.example.goalinproject.customer_relationship_management.cron;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadPoolService;
import org.example.goalinproject.customer_relationship_management.service.CrmSettingService;
import org.example.goalinproject.customer_relationship_management.dto.SettingDto.PipelineDto;
import org.example.goalinproject.customer_relationship_management.service.impl.CrmWorkflowExecutionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CrmScheduler {

    private final CrmLeadPoolService crmLeadPoolService;
    private final CrmSettingService crmSettingService;

    // 🌟 CHỈ DÙNG 1 SERVICE DUY NHẤT CHO AUTOMATION
    private final CrmWorkflowExecutionService crmWorkflowExecutionService;

    // 1. MÁY HÚT RÁC: Quét khách vi phạm SLA mỗi 30 phút
    @Scheduled(cron = "0 0/30 * * * ?")
    public void runSlaCheck() {
        log.info("⏰ [CRM-SCHEDULER] Chạy Job quét hạn chót SLA (4 tiếng)...");
        try {
            int revokedCount = crmLeadPoolService.revokeOverdueLeads();
            if (revokedCount > 0) log.info("✅ Đã thu hồi {} khách vi phạm SLA.", revokedCount);
        } catch (Exception e) {
            log.error("❌ Lỗi Job SLA: {}", e.getMessage());
        }
    }

    // 2. MÁY BƠM SỐ: Tự động vét "Ao Chung" chia cho Sale mỗi 15 phút
    @Scheduled(cron = "0 0/15 * * * ?")
    public void autoDistributeLeads() {
        log.info("⏰ [CRM-SCHEDULER] Chạy Job chia số (Round-Robin)...");
        try {
            List<PipelineDto> activePipelines = crmSettingService.getAllPipelines();
            int totalDistributed = 0;
            for (PipelineDto p : activePipelines) {
                if (p.getIsActive()) {
                    totalDistributed += crmLeadPoolService.distributeLeadsAuto(p.getId());
                }
            }
            if (totalDistributed > 0) {
                log.info("✅ Đã chia tự động {} khách hàng.", totalDistributed);
            }
        } catch (Exception e) {
            log.error("❌ Lỗi Job Chia Số: {}", e.getMessage());
        }
    }

    // =========================================================
    // 🌟 3. ROBOT 1: NGƯỜI GÁC CỔNG (Chu kỳ 5 phút)
    // =========================================================
//    @Scheduled(cron = "0 0/5 * * * ?")
    @Scheduled(cron = "0 * * * * ?")
    public void runAutomationEnroller() {
        log.info("⏰ [AUTOMATION] Chạy Job quét Phân khúc tìm khách mới...");
        try {
            crmWorkflowExecutionService.scanAndEnrollLeads();
        } catch (Exception e) {
            log.error("❌ Lỗi hệ thống Automation Enroller: {}", e.getMessage());
        }
    }

    // =========================================================
    // 🌟 4. ROBOT 2: NGƯỜI VẬN HÀNH (Chu kỳ 1 phút)
    // =========================================================
    @Scheduled(cron = "0 * * * * ?")
    public void runWorkflowEngine() {
        log.info("⏰ [AUTOMATION] Chạy Job thực thi Kịch bản...");
        try {
            crmWorkflowExecutionService.executePendingWorkflows();
        } catch (Exception e) {
            log.error("❌ Lỗi hệ thống Automation Executor: {}", e.getMessage());
        }
    }

    // 5. MÁY QUÉT RÁC: Dọn dẹp tiến trình cũ lúc 2 giờ sáng
    @Scheduled(cron = "0 0 2 * * ?")
    public void autoCleanupEnrollments() {
        log.info("⏰ [CRM-SCHEDULER] Bắt đầu dọn dẹp dữ liệu Automation cũ...");
        try {
            crmWorkflowExecutionService.cleanupOldData(30);
        } catch (Exception e) {
            log.error("❌ Lỗi Job dọn dẹp: {}", e.getMessage());
        }
    }

    // =========================================================
    // 🌟 6. MÁY THU HỒI: Chạy lúc 00:00 mỗi đêm (Dọn khách nguội quá 14 ngày)
    // =========================================================
    @Scheduled(cron = "0 0 0 * * ?")
    public void autoRevokeStaleLeads() {
        log.info("⏰ [CRM-SCHEDULER] Bắt đầu quét và thu hồi khách bị ngâm quá 14 ngày...");
        try {
            int revokedCount = crmLeadPoolService.revokeStaleLeads(14);
            if (revokedCount > 0) {
                log.warn("🚨 Đã tự động tước quyền chăm sóc và thu hồi {} khách hàng nguội về Ao chung.", revokedCount);
            } else {
                log.info("✅ Không có khách hàng nào bị ngâm quá hạn.");
            }
        } catch (Exception e) {
            log.error("❌ Lỗi Job Thu hồi khách: {}", e.getMessage());
        }
    }
}