package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.customer_relationship_management.dto.response.InteractionTimelineResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmInteractionService;
import org.example.goalinproject.entity.CrmAutomationCampaign;
import org.example.goalinproject.entity.CrmTemplate;
import org.example.goalinproject.entity.CrmMarketingInteraction;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.repository.CrmAutomationCampaignRepository;
import org.example.goalinproject.repository.CrmTemplateRepository;
import org.example.goalinproject.repository.CrmMarketingInteractionRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrmInteractionServiceImpl implements CrmInteractionService {

    private final CrmMarketingInteractionRepository interactionRepository;
    private final CrmTemplateRepository templateRepository;
    private final CrmAutomationCampaignRepository campaignRepository;
    private final CrmLeadRepository leadRepository; // 🌟 Inject thêm CrmLeadRepository

    @Override
    @Transactional(readOnly = true)
    public List<InteractionTimelineResponse> getLeadInteractions(Long leadId) {
        List<CrmMarketingInteraction> interactions = interactionRepository.findByLeadIdOrderByCreatedAtDesc(leadId);
        if (interactions.isEmpty()) return new ArrayList<>();

        // 1. Gom nhóm ID để Query 1 lần
        List<Long> templateIds = interactions.stream().map(CrmMarketingInteraction::getTemplateId).distinct().collect(Collectors.toList());
        List<Long> campaignIds = interactions.stream().map(CrmMarketingInteraction::getCampaignId).distinct().collect(Collectors.toList());

        // 2. Fetch Data và chuyển thành Map (Từ điển)
        Map<Long, CrmTemplate> templateMap = templateRepository.findAllById(templateIds).stream()
                .collect(Collectors.toMap(CrmTemplate::getId, Function.identity()));

        Map<Long, CrmAutomationCampaign> campaignMap = campaignRepository.findAllById(campaignIds).stream()
                .collect(Collectors.toMap(CrmAutomationCampaign::getId, Function.identity()));

        // 3. Mapping Data
        return interactions.stream().map(inter -> {
            CrmTemplate tpl = templateMap.get(inter.getTemplateId());
            CrmAutomationCampaign camp = campaignMap.get(inter.getCampaignId());

            return InteractionTimelineResponse.builder()
                    .interactionId(inter.getId())
                    .leadId(inter.getLeadId())
                    .campaignId(inter.getCampaignId())
                    .campaignName(camp != null ? camp.getName() : "Chiến dịch ẩn/đã xóa")
                    .templateId(inter.getTemplateId())
                    .templateName(tpl != null ? tpl.getName() : "Mẫu đã xóa")
                    .channel(tpl != null ? tpl.getChannel() : "UNKNOWN")
                    .interactionType(inter.getInteractionType())
                    .trackingData(inter.getTrackingData())
                    .details(inter.getDetails()) // 🌟 Map trường details
                    .interactedAt(inter.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InteractionTimelineResponse> getCampaignInteractions(Long campaignId) {
        List<CrmMarketingInteraction> interactions = interactionRepository.findByCampaignIdOrderByCreatedAtDesc(campaignId);
        if (interactions.isEmpty()) return new ArrayList<>();

        // 1. Gom nhóm ID Template và ID Khách hàng
        List<Long> templateIds = interactions.stream().map(CrmMarketingInteraction::getTemplateId).distinct().collect(Collectors.toList());
        List<Long> leadIds = interactions.stream().map(CrmMarketingInteraction::getLeadId).distinct().collect(Collectors.toList());

        // 2. Fetch Templates
        Map<Long, CrmTemplate> templateMap = templateRepository.findAllById(templateIds).stream()
                .collect(Collectors.toMap(CrmTemplate::getId, Function.identity()));

        // 3. 🌟 Fetch Leads và tạo Map (Từ điển chứa Tên khách thật)
        Map<Long, String> leadNameMap = leadRepository.findAllById(leadIds).stream()
                .collect(Collectors.toMap(
                        CrmLead::getId,
                        lead -> lead.getFullName() != null ? lead.getFullName() : "Khách không có tên"
                ));

        // 4. Mapping Data
        return interactions.stream().map(inter -> {
            CrmTemplate tpl = templateMap.get(inter.getTemplateId());

            // 🌟 Lấy tên thật từ Map, dự phòng hiển thị ID nếu rớt
            String realLeadName = leadNameMap.getOrDefault(inter.getLeadId(), "Khách hàng #" + inter.getLeadId());

            return InteractionTimelineResponse.builder()
                    .interactionId(inter.getId())
                    .leadId(inter.getLeadId())
                    .leadName(realLeadName) // 🌟 Đắp tên thật vào DTO
                    .campaignId(inter.getCampaignId())
                    .templateId(inter.getTemplateId())
                    .templateName(tpl != null ? tpl.getName() : "Mẫu đã xóa")
                    .channel(tpl != null ? tpl.getChannel() : "UNKNOWN")
                    .interactionType(inter.getInteractionType())
                    .trackingData(inter.getTrackingData())
                    .details(inter.getDetails()) // 🌟 Map trường details
                    .interactedAt(inter.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void handleEmailWebhook(Map<String, Object> payload) {
        log.info("📥 [WEBHOOK] Nhận sự kiện từ Brevo: {}", payload);

        // 1. Lấy email
        String email = payload.getOrDefault("email", "").toString();
        if (email.isEmpty()) {
            log.warn("⚠️ Payload không có email");
            return;
        }

        // 2. TÌM LEAD - NẾU KHÔNG CÓ THÌ BỎ QUA LUÔN (CHỐNG LỖI ROLLBACK)
        CrmLead lead = leadRepository.findFirstByEmail(email).orElse(null);
        if (lead == null) {
            log.warn("🛑 KHÔNG THẤY KHÁCH HÀNG (Email: {}). Bỏ qua lưu Database!", email);
            return;
        }

        // 3. Khởi tạo Interaction an toàn
        CrmMarketingInteraction interaction = new CrmMarketingInteraction();
        interaction.setLeadId(lead.getId());

        // Fix chống tràn cột (Truncation)
        String rawData = payload.toString();
        interaction.setTrackingData(rawData.length() > 250 ? rawData.substring(0, 250) + "..." : rawData);

        // 4. Bóc tách Campaign ID & Template ID
        try {
            Object tagsObj = payload.get("tags");
            if (tagsObj instanceof List<?>) {
                List<?> tags = (List<?>) tagsObj;
                for (Object tagObj : tags) {
                    String tag = tagObj.toString();

                    if (tag.startsWith("campaign_")) {
                        interaction.setCampaignId(Long.parseLong(tag.replace("campaign_", "")));
                    }

                    if (tag.startsWith("template_")) {
                        // Lấy ID của Brevo (Ví dụ: "21")
                        String brevoTplIdStr = tag.replace("template_", "");

                        // 🌟 FIX LỖI KHÓA NGOẠI: Dò tìm ID nội bộ trong bảng crm_templates
                        CrmTemplate matchedTemplate = templateRepository.findAll().stream()
                                .filter(t -> brevoTplIdStr.equals(t.getProviderTemplateId()))
                                .findFirst()
                                .orElse(null);

                        if (matchedTemplate != null) {
                            // Nếu tìm thấy, lưu ID nội bộ (Ví dụ: 1, 2)
                            interaction.setTemplateId(matchedTemplate.getId());
                        } else {
                            log.warn("⚠️ Không tìm thấy Template nội bộ nào khớp với ID Brevo: {}", brevoTplIdStr);
                            // Bỏ qua không set templateId để tránh lỗi Foreign Key
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("⚠️ Lỗi bóc tách tags: {}", e.getMessage());
        }

        // 5. Phân loại Event
        String event = payload.getOrDefault("event", "").toString();
        switch (event) {
            case "click":
                interaction.setInteractionType("EMAIL_CLICKED");
                interaction.setDetails("🔗 URL: " + payload.getOrDefault("link", ""));
                break;
            case "opened":
            case "unique_opened":
                interaction.setInteractionType("EMAIL_OPENED");
                interaction.setDetails("📄 Tiêu đề: " + payload.getOrDefault("subject", ""));
                break;
            case "delivered":
                interaction.setInteractionType("EMAIL_DELIVERED");
                interaction.setDetails("📤 Đã giao tới: " + email);
                break;
            case "hard_bounce":
            case "soft_bounce":
            case "bounced":
                interaction.setInteractionType("EMAIL_BOUNCED");
                interaction.setDetails("🛑 Lỗi gửi/Bounced: " + email);
                break;
            case "spam":
                interaction.setInteractionType("EMAIL_SPAM");
                interaction.setDetails("⚠️ Khách đánh dấu Spam!");
                break;
            default:
                interaction.setInteractionType("EMAIL_" + event.toUpperCase());
                interaction.setDetails("ℹ️ Sự kiện: " + event);
                break;
        }

        // 6. LƯU (Đã bỏ try-catch để an toàn)
        interactionRepository.save(interaction);
        log.info("✅ Đã ghi nhận tương tác [{}] cho Lead ID: {}", event, lead.getId());
    }
}