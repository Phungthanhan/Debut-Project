package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.customer_relationship_management.dto.request.LeadCreateRequest;
import org.example.goalinproject.customer_relationship_management.service.CrmInteractionService;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadPoolService;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadService;
import org.example.goalinproject.entity.CrmPipeline;
import org.example.goalinproject.repository.CrmPipelineRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/public/webhooks")
@RequiredArgsConstructor
@Slf4j
public class CrmPublicWebhookController {

    private final CrmLeadService crmLeadService;
    private final CrmLeadPoolService crmLeadPoolService;
    private final CrmPipelineRepository pipelineRepository;
    private final CrmInteractionService crmInteractionService;
    private final ApplicationEventPublisher eventPublisher;

    // Chìa khóa chống Spam (Cấu hình trong file application.yml)
    @Value("${crm.webhook.secret:goalin_default_secret_2026}")
    private String webhookSecret;

    // 🌟 URL TÁCH RIÊNG CHO TỪNG LUỒNG (pipelineId)
    @PostMapping("/pipelines/{pipelineId}/catch")
    public ApiResponse<String> catchLeadFromExternal(
            @PathVariable Long pipelineId,
            @RequestParam(value = "token", required = true) String token, // 🌟 Lấy token từ URL (?token=...)
            @RequestBody Map<String, Object> payload) {

        // 1. Tìm Pipeline trong Database và kiểm tra Token bảo mật
        CrmPipeline pipeline = pipelineRepository.findById(pipelineId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Pipeline này!"));

        if (pipeline.getWebhookToken() == null || !pipeline.getWebhookToken().equals(token)) {
            log.warn(" [WEBHOOK] Từ chối truy cập! Sai Webhook Token cho Pipeline {}", pipelineId);
            throw new RuntimeException("Truy cập bị từ chối. Sai mã bảo mật Webhook.");
        }

        log.info(" [WEBHOOK] Nhận khách hàng mới vào luồng {}: {}", pipelineId, payload);

        // 2. Bóc tách dữ liệu từ payload (LadiPage / Form)
        String fullName = payload.getOrDefault("name", "").toString();
        String phone = payload.getOrDefault("phone", "").toString();
        String email = payload.getOrDefault("email", "").toString();
        String utmSource = payload.getOrDefault("utm_source", "WEB_AUTO").toString();

        if (fullName.isEmpty() || phone.isEmpty()) {
            throw new RuntimeException("Thiếu thông tin Tên hoặc SĐT!");
        }

        // 3. Lưu Khách hàng vào Database
        LeadCreateRequest request = new LeadCreateRequest();
        request.setRawName(fullName);
        request.setRawPhone(phone);
        request.setEmail(email);
        request.setUtmSource(utmSource);
        request.setPipelineId(pipelineId);

        crmLeadService.createLead(request);

        // 4. Kích hoạt luồng chia số tự động
        try {
            crmLeadPoolService.distributeLeadsAuto(pipelineId);
        } catch (Exception e) {
            log.error("Lỗi khi chạy chia số tự động cho webhook: ", e);
        }

        return ApiResponse.success("Đã ghi nhận và tự động điều phối Lead!");
    }

    @PostMapping("/email/events")
    public ApiResponse<String> catchBrevoWebhook(@RequestBody Map<String, Object> payload) {
        // Ném dữ liệu xuống Service xử lý
        crmInteractionService.handleEmailWebhook(payload);
        try {
            String eventType = (String) payload.get("event");

            // Nếu Brevo báo về là khách đã "opened" (mở) email
            if ("opened".equals(eventType)) {
                // Tùy vào cách bạn truyền data lên Brevo, giả sử ID khách hàng nằm ở key "leadId"
                Object leadIdObj = payload.get("leadId"); // Chú ý: Đổi "leadId" thành key thực tế nếu Brevo của bạn cấu hình tên khác

                if (leadIdObj != null) {
                    Long leadId = Long.valueOf(leadIdObj.toString());

                    // Phát tiếng hét cho CrmAutomationTriggerListener nghe thấy và bật Popup
                    org.example.goalinproject.customer_relationship_management.listener.CrmAutomationTriggerListener.LeadTriggerEvent event
                            = new org.example.goalinproject.customer_relationship_management.listener.CrmAutomationTriggerListener.LeadTriggerEvent(leadId, "EMAIL_OPEN", "Khách mở email");

                    eventPublisher.publishEvent(event);
                }
            }
        } catch (Exception e) {
            log.error("⚠️ Lỗi khi phát sự kiện Live Stream Webhook: ", e);
        }
        // Trả về ApiResponse theo chuẩn của project
        return ApiResponse.success("OK");
    }
}
