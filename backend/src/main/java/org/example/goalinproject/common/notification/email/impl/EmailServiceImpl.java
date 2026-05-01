package org.example.goalinproject.common.notification.email.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.email.EmailService;
import org.example.goalinproject.disc.test.service.ClientDiscTestService;
import org.example.goalinproject.common.notification.utils.SmartTemplateMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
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

    @Autowired
    @Lazy
    private ClientDiscTestService clientDiscTestService;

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

        if (params != null && !params.isEmpty()) {
            requestBody.put("params", params);

            // 🌟 NINJA FIX: GẮN TAGS CHO BREVO ĐỂ WEBHOOK BIẾT ĐƯỜNG TRẢ VỀ CAMPAIGN NÀO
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

            // 🌟 NINJA FIX: GẮN TAGS TƯƠNG TỰ BÊN TRÊN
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

            // 🌟 1. KIỂM TRA LOG THẬT SỰ CỦA NOTIFICATION_TYPE
            log.info("🔍 Router nhận yêu cầu gửi Mail: Type = [{}], Email = [{}]", notificationType, toEmail);

            // ===============================================================
            // 🚀 LUỒNG MỚI: DÀNH RIÊNG CHO CRM AUTOMATION (CÁCH LY AN TOÀN)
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
            // 🛡️ LUỒNG CŨ: GIỮ NGUYÊN 100% CHO CÁC MODULE KHÁC CỦA DỰ ÁN
            // ===============================================================
            else {
                // 2. Ưu tiên 1: Đọc TRỰC TIẾP TỪ DATABASE
                if (notificationType != null && !notificationType.isEmpty()) {
                    templateId = templateConfigRepository.findByTypeCode(notificationType)
                            .map(org.example.goalinproject.entity.NotificationTemplateConfig::getBrevoTemplateId)
                            .orElse(null);
                    log.info("🔍 ID tìm thấy từ Database cho type {}: {}", notificationType, templateId);
                }

                // 3. Ưu tiên 2 (BỌC LẠI KỸ HƠN): Chỉ lấy từ Params nếu cái Type ở trên là vô nghĩa
                // LƯU Ý: Params.get("templateId") chính là cái số CŨ KỸ do Enum set vào lúc tạo Queue
                if (templateId == null && params.containsKey("templateId") && params.get("templateId") != null) {
                    templateId = Long.valueOf(params.get("templateId").toString());
                    log.warn("⚠️ Không tìm thấy Type [{}] trong DB, dùng Fallback ID từ params: {}", notificationType, templateId);
                }
            }

            // 4. Fallback cuối cùng (Cho cả hệ thống)
            if (templateId == null || templateId == 0L) {
                log.warn("⚠️ Mọi nỗ lực lấy ID đều thất bại. Ép gửi bằng Template mặc định: 6");
                templateId = 6L;
            }

            // Xử lý Logic đặc biệt: Đính kèm file động (DISC Report)
            if ("DISC_REPORT".equals(notificationType)) {
                Long userId = Long.valueOf(params.get("userId").toString());
                Long resultId = Long.valueOf(params.get("resultId").toString());
                byte[] pdfBytes = clientDiscTestService.getReportPdf(userId, resultId);

                sendTemplateEmailWithAttachment(toEmail, templateId, params, "Ket_Qua_DISC_Goalin.pdf", pdfBytes);
            } else {
                // 🔥 GIAI ĐOẠN QUAN TRỌNG: Map các biến nội bộ thành Shortcode Tiếng Việt cho Brevo
                Map<String, Object> finalBrevoParams = SmartTemplateMapper.mapToBrevoShortcodes(params);

                log.info("🚀 [QUEUE WORKER] Sending {} to {}. Template: {}", notificationType, toEmail, templateId);
                sendTemplateEmail(toEmail, templateId, finalBrevoParams);
            }
        } catch (Exception e) {
            log.error("❌ Failed to route email {}: {}", notificationType, e.getMessage());
        }
    }

    // =========================================================================
    // 3. LEGACY WRAPPERS (Giữ lại Interface cũ để không báo lỗi đỏ, nhưng chuyển luồng vào Router)
    // =========================================================================

    @Override
    @Async
    public boolean sendEmailSync(String to, String subject, String body) {
        // Thay vì gửi HTML thô, chúng ta "ép" nó vào Template SYSTEM để giữ giao diện chuyên nghiệp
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