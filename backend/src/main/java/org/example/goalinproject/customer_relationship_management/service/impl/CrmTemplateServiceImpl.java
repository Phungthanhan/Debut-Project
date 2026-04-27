package org.example.goalinproject.customer_relationship_management.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.customer_relationship_management.dto.request.CrmTemplateRequest;
import org.example.goalinproject.customer_relationship_management.dto.request.TestSendRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CrmTemplateResponse;
import org.example.goalinproject.customer_relationship_management.integration.BrevoApiClient;
import org.example.goalinproject.customer_relationship_management.service.CrmTemplateService;
import org.example.goalinproject.entity.CrmTemplate;
import org.example.goalinproject.repository.CrmTemplateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrmTemplateServiceImpl implements CrmTemplateService {

    private final CrmTemplateRepository templateRepository;

    @Value("${brevo.api.key}")
    private String brevoApiKey;

    @Value("${brevo.api.template-url}")
    private String brevoTemplateUrl;

    private final RestTemplate restTemplate; // Bác đã khai báo Bean này ở file Config đợt trước rồi
    private final ObjectMapper objectMapper;
    private final BrevoApiClient brevoApiClient;
    private final NotificationFacadeService notificationFacadeService;

    @Override
    @Transactional(readOnly = true)
    public List<CrmTemplateResponse> getTemplates(String channel) {
        List<CrmTemplate> templates = (channel != null && !channel.isEmpty())
                ? templateRepository.findByChannel(channel.toUpperCase())
                : templateRepository.findAll();

        return templates.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CrmTemplateResponse createTemplate(CrmTemplateRequest request) {
        CrmTemplate template = CrmTemplate.builder()
                .name(request.getName())
                .type(request.getType())
                .channel(request.getChannel() != null ? request.getChannel().toUpperCase() : "EMAIL")
                // Không có content nữa
                .requiredVariables(request.getRequiredVariables()) // Thay vì variablesJson
                .providerTemplateId(request.getProviderTemplateId())
                .subject(request.getSubject())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
        return mapToDto(templateRepository.save(template));
    }

    @Override
    @Transactional
    public CrmTemplateResponse updateTemplate(Long id, CrmTemplateRequest request) {
        CrmTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Template"));

        template.setName(request.getName());
        template.setType(request.getType());
        template.setRequiredVariables(request.getRequiredVariables());
        template.setProviderTemplateId(request.getProviderTemplateId());
        template.setSubject(request.getSubject());
        if (request.getIsActive() != null) template.setIsActive(request.getIsActive());

        return mapToDto(templateRepository.save(template));
    }

    @Override
    @Transactional
    public void deleteTemplate(Long id) {
        templateRepository.deleteById(id);
    }

    // =========================================================
    // 🌟 API ĐỒNG BỘ TỪ BÊN THỨ 3
    // =========================================================
    @Override
    @Transactional
    public String syncZaloTemplates() {
        log.info("Bắt đầu đồng bộ mẫu Zalo ZNS từ Zalo OA...");

        // TODO: Call API Zalo lấy danh sách Template
        /* GIẢ LẬP KẾT QUẢ TỪ ZALO OA:
           zaloTemplates sẽ chứa list variables: ["ten_khach_hang", "ngay_hen"]
           Bác chỉ việc lưu cái list đó vào cột requiredVariables là xong!

           CrmTemplate newT = CrmTemplate.builder()
                        .name(zTemplate.getTemplateName())
                        .channel("ZALO")
                        .providerTemplateId(zTemplate.getTemplateId())
                        .requiredVariables(zTemplate.getListParams()) // Array String từ Zalo
                        .lastSyncedAt(LocalDateTime.now())
                        .isActive(true)
                        .build();
        */

        return "Đồng bộ thành công mẫu từ hệ thống đối tác.";
    }

    @Override
    public void testSendTemplate(Long id, TestSendRequest request) {
        CrmTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Template để gửi test"));

        String recipient = request.getRecipient();
        if (recipient == null || recipient.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập người nhận (Email hoặc SĐT)");
        }

        switch (template.getChannel()) {
            case "EMAIL":
                log.info("Gửi test Email Template ID [{}] tới {}", template.getProviderTemplateId(), recipient);

                try {
                    Long brevoTemplateId = Long.parseLong(template.getProviderTemplateId());

                    Map<String, Object> testVariables = request.getTestVariables() != null
                            ? request.getTestVariables()
                            : new java.util.HashMap<>();

                    // 🌟 CHUẨN PAYLOAD: Dùng CustomCampaignPayload cho biến động CRM
                    NotificationPayloads.CustomCampaignPayload payload = new NotificationPayloads.CustomCampaignPayload(
                            null,
                            recipient,
                            testVariables
                    );

                    // 🔥 GỌI QUA FACADE
                    notificationFacadeService.sendCrmEmailToGuest(recipient, brevoTemplateId, payload);

                } catch (NumberFormatException e){
                    throw new RuntimeException("Provider Template ID không hợp lệ (Phải là số).");
                }
                break;

            case "ZALO":
                log.info("Gửi test Zalo ZNS ID [{}] tới SĐT {}", template.getProviderTemplateId(), recipient);
                // TODO Zalo: Tạm thời throw lỗi để báo Frontend biết chưa xong phần Zalo
                throw new RuntimeException("Tính năng gửi test Zalo đang được phát triển.");

            default:
                throw new RuntimeException("Kênh gửi " + template.getChannel() + " chưa hỗ trợ.");
        }
    }

    private CrmTemplateResponse mapToDto(CrmTemplate template) {
        return CrmTemplateResponse.builder()
                .id(template.getId())
                .name(template.getName())
                .type(template.getType())
                .channel(template.getChannel())
                // .content() không còn
                .requiredVariables(template.getRequiredVariables())
                .providerTemplateId(template.getProviderTemplateId())
                .subject(template.getSubject())
                .isActive(template.getIsActive())
                .lastSyncedAt(template.getLastSyncedAt())
                .build();
    }

    // =========================================================
    // 🌟 API ĐỒNG BỘ TỪ BREVO (SENDINBLUE)
    // =========================================================
    @Override
    @Transactional
    public String syncBrevoTemplates() {
        log.info("Bắt đầu đồng bộ mẫu Email thông qua BrevoApiClient...");

        // 1. Gọi qua Cổng kết nối để lấy danh sách (Giấu kín logic HTTP)
        JsonNode templatesNode = brevoApiClient.fetchTemplates(brevoApiKey);

        if (templatesNode == null || templatesNode.isEmpty()) {
            return "Không có dữ liệu trả về từ cổng Brevo.";
        }

        int newCount = 0;
        int updateCount = 0;

        // 2. Logic nghiệp vụ (Business Logic): Xử lý JSON và lưu Database
        for (JsonNode node : templatesNode) {
            String brevoId = node.get("id").asText();
            String name = node.has("name") ? node.get("name").asText() : "";
            String subject = node.has("subject") ? node.get("subject").asText() : "";
            boolean isActive = node.has("isActive") ? node.get("isActive").asBoolean() : true;

            String htmlContent = node.has("htmlContent") ? node.get("htmlContent").asText() : "";
            List<String> requiredVariables = extractVariablesFromBrevoHtml(htmlContent);

            var existingOpt = templateRepository.findByProviderTemplateIdAndChannel(brevoId, "EMAIL");

            if (existingOpt.isPresent()) {
                CrmTemplate t = existingOpt.get();
                t.setName(name);
                t.setSubject(subject);
                t.setIsActive(isActive);
                t.setRequiredVariables(requiredVariables);
                t.setLastSyncedAt(LocalDateTime.now());
                templateRepository.save(t);
                updateCount++;
            } else {
                CrmTemplate newT = CrmTemplate.builder()
                        .providerTemplateId(brevoId)
                        .name(name)
                        .channel("EMAIL")
                        .type("GENERAL")
                        .subject(subject)
                        .requiredVariables(requiredVariables)
                        .isActive(isActive)
                        .lastSyncedAt(LocalDateTime.now())
                        .build();
                templateRepository.save(newT);
                newCount++;
            }
        }

        return String.format("Đồng bộ hoàn tất. Thêm mới: %d mẫu, Cập nhật: %d mẫu.", newCount, updateCount);
    }

    private List<String> extractVariablesFromBrevoHtml(String htmlContent) {
        Set<String> variables = new HashSet<>();
        if (htmlContent == null || htmlContent.isEmpty()) {
            return new ArrayList<>();
        }

        // Regex tìm tất cả các chuỗi nằm trong {{ ... }}
        // VD: {{ params.STUDENT_NAME }} -> bắt được "params.STUDENT_NAME"
        Pattern pattern = Pattern.compile("\\{\\{\\s*([a-zA-Z0-9_\\.]+)\\s*\\}\\}");
        Matcher matcher = pattern.matcher(htmlContent);

        while (matcher.find()) {
            String rawVariable = matcher.group(1).trim();

            // Lọc bỏ tiền tố của Brevo để đưa về chuẩn của CRM bác
            // VD: "params.studentName" -> "studentName"
            if (rawVariable.startsWith("params.")) {
                rawVariable = rawVariable.replace("params.", "");
            } else if (rawVariable.startsWith("contact.")) {
                rawVariable = rawVariable.replace("contact.", "");
            }

            // Bỏ qua các biến hệ thống mặc định của Brevo (như unsubscribe link)
            if (!rawVariable.equalsIgnoreCase("unsubscribe") && !rawVariable.equalsIgnoreCase("mirror")) {
                variables.add(rawVariable);
            }
        }

        return new ArrayList<>(variables); // Dùng HashSet để tự động loại bỏ biến trùng lặp
    }
}