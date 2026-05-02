package org.example.goalinproject.common.notification.email.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.common.notification.utils.SmartTemplateMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final RestTemplate restTemplate;

    @Autowired
    private org.example.goalinproject.repository.NotificationTemplateConfigRepository templateConfigRepository;

    @Value("${brevo.api.key}")
    private String apiKey;

    @Value("${brevo.api.url}")
    private String apiUrl;

    @Value("${brevo.sender.email}")
    private String senderEmail;

    @Value("${brevo.sender.name}")
    private String senderName;

    // =========================================================================
    // 1. CORE SENDING METHODS (Giao tiếp thuần túy với Brevo API)
    // =========================================================================

    @Override
    public boolean sendTemplateEmail(String to, Long templateId, Map<String, Object> params) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("sender", Map.of("name", senderName, "email", senderEmail));
        requestBody.put("to", List.of(Map.of("email", to)));
        requestBody.put("templateId", templateId);

        // 🔥 THUẬT TOÁN BẮT FILE ĐÍNH KÈM TỰ ĐỘNG (Từ code của Vợ)
        if (params != null && params.containsKey("attachments")) {
            Object attachmentsObj = params.get("attachments");
            if (attachmentsObj instanceof List) {
                List<?> attachmentsList = (List<?>) attachmentsObj;
                if (!attachmentsList.isEmpty()) {
                    requestBody.put("attachment", attachmentsList);
                }
            }
            // Móc ra rồi thì phải xóa đi khỏi params để biến động trong thư không bị lỗi
            params.remove("attachments");
        }

        if (params != null && !params.isEmpty()) {
            requestBody.put("params", params);

            // 🌟 NINJA FIX: GẮN TAGS CHO BREVO (Từ code của Team CRM)
            if (params.containsKey("campaignId") && params.get("campaignId") != null) {
                String campaignId = params.get("campaignId").toString();
                requestBody.put("tags", List.of("campaign_" + campaignId, "template_" + templateId));
            }
        }
        return callBrevoApi(requestBody);
    }

    @Override
    public boolean sendTemplateEmailWithAttachment(String to, Long templateId, Map<String, Object> params, String fileName, byte[] fileData) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("sender", Map.of("name", senderName, "email", senderEmail));
        requestBody.put("to", List.of(Map.of("email", to)));
        requestBody.put("templateId", templateId);

        if (params != null && !params.isEmpty()) {
            requestBody.put("params", params);

            // 🌟 NINJA FIX: GẮN TAGS CHO BREVO (Từ code của Team CRM)
            if (params.containsKey("campaignId") && params.get("campaignId") != null) {
                String campaignId = params.get("campaignId").toString();
                requestBody.put("tags", List.of("campaign_" + campaignId, "template_" + templateId));
            }
        }

        if (fileData != null && fileData.length > 0) {
            String base64Content = Base64.getEncoder().encodeToString(fileData);
            requestBody.put("attachment", List.of(Map.of("name", fileName, "content", base64Content)));
        }
        return callBrevoApi(requestBody);
    }

    private boolean callBrevoApi(Map<String, Object> requestBody) {
        try {
            String cleanApiKey = (apiKey != null) ? apiKey.trim() : "";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("api-key", cleanApiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            log.error("❌ Brevo API Error [{}]: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return false;
        } catch (Exception e) {
            log.error("❌ RestTemplate Exception: {}", e.getMessage());
            return false;
        }
    }

    // =========================================================================
    // 2. TEMPLATE ROUTER (Đích đến cuối cùng của mọi thông báo từ Queue)
    // =========================================================================

    @Override
    public void routeAndSendEmail(String toEmail, String notificationType, Map<String, Object> params) {
        if (params == null) params = new HashMap<>();

        try {
            Long templateId = null;

            log.info("🔍 Router nhận yêu cầu gửi Mail: Type = [{}], Email = [{}]", notificationType, toEmail);

            // ===============================================================
            // 🚀 LUỒNG MỚI: DÀNH RIÊNG CHO CRM AUTOMATION (Từ Team CRM)
            // ===============================================================
            if ("CUSTOM_CAMPAIGN".equals(notificationType)) {
                log.info("🤖 Kích hoạt luồng gửi Mail động cho CRM Automation...");
                if (params.containsKey("fallbackTemplateId") && params.get("fallbackTemplateId") != null) {
                    try {
                        templateId = Long.valueOf(params.get("fallbackTemplateId").toString());
                        log.info("🎯 [CRM] Lấy thành công Template ID ({}) từ fallbackTemplateId!", templateId);
                    } catch (NumberFormatException e) {
                        log.warn("⚠️ [CRM] fallbackTemplateId không hợp lệ: {}", params.get("fallbackTemplateId"));
                    }
                } else if (params.containsKey("templateId") && params.get("templateId") != null) {
                    try {
                        templateId = Long.valueOf(params.get("templateId").toString());
                        log.info("🎯 [CRM] Lấy thành công Template ID ({}) từ templateId cũ!", templateId);
                    } catch (NumberFormatException e) {
                        log.warn("⚠️ [CRM] templateId không hợp lệ: {}", params.get("templateId"));
                    }
                }
            }
            // ===============================================================
            // 🛡️ LUỒNG CŨ: GIỮ NGUYÊN 100% CHO CÁC MODULE KHÁC
            // ===============================================================
            else {
                if (notificationType != null && !notificationType.isEmpty()) {
                    templateId = templateConfigRepository.findByTypeCode(notificationType)
                            .map(org.example.goalinproject.entity.NotificationTemplateConfig::getBrevoTemplateId)
                            .orElse(null);
                    log.info("🔍 ID tìm thấy từ Database cho type {}: {}", notificationType, templateId);
                }

                if (templateId == null && params.containsKey("templateId") && params.get("templateId") != null) {
                    templateId = Long.valueOf(params.get("templateId").toString());
                    log.warn("⚠️ Không tìm thấy Type [{}] trong DB, dùng Fallback ID từ params: {}", notificationType, templateId);
                }
            }

            if (templateId == null || templateId == 0L) {
                log.warn("⚠️ Mọi nỗ lực lấy ID đều thất bại. Ép gửi bằng Template mặc định: 6");
                templateId = 6L;
            }

            // 🔥 ĐÃ DỠ BỎ KHỐI LỆNH IF "DISC_REPORT" GÂY LỖI Ở ĐÂY.
            // Hệ thống bây giờ đã đủ thông minh để tự động nạp URL file vào attachment!

            // 🔥 GIAI ĐOẠN QUAN TRỌNG: Map các biến nội bộ thành Shortcode Tiếng Việt cho Brevo
            Map<String, Object> finalBrevoParams = SmartTemplateMapper.mapToBrevoShortcodes(params);

            log.info("🚀 [QUEUE WORKER] Sending {} to {}. Template: {}", notificationType, toEmail, templateId);
            sendTemplateEmail(toEmail, templateId, finalBrevoParams);

        } catch (Exception e) {
            log.error("❌ Failed to route email {}: {}", notificationType, e.getMessage());
        }
    }

    // =========================================================================
    // 3. LEGACY WRAPPERS
    // =========================================================================

    @Override
    @Async
    public boolean sendEmailSync(String to, String subject, String body) {
        Map<String, Object> fallbackParams = new HashMap<>();
        fallbackParams.put("subjectTitle", subject);
        fallbackParams.put("mainMessage", body);
        routeAndSendEmail(to, "SYSTEM", fallbackParams);
        return true;
    }

    @Override
    @Async
    public void sendEmail(String to, String subject, String body) {
        sendEmailSync(to, subject, body);
    }
}