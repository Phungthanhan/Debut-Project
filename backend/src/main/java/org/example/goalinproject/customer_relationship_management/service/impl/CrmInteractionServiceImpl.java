package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.customer_relationship_management.dto.response.InteractionTimelineResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmInteractionService;
import org.example.goalinproject.entity.CrmAutomationCampaign;
import org.example.goalinproject.entity.CrmTemplate;
import org.example.goalinproject.entity.CrmMarketingInteraction;
import org.example.goalinproject.repository.CrmAutomationCampaignRepository;
import org.example.goalinproject.repository.CrmTemplateRepository;
import org.example.goalinproject.repository.CrmMarketingInteractionRepository;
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
                    .interactedAt(inter.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InteractionTimelineResponse> getCampaignInteractions(Long campaignId) {
        List<CrmMarketingInteraction> interactions = interactionRepository.findByCampaignIdOrderByCreatedAtDesc(campaignId);
        if (interactions.isEmpty()) return new ArrayList<>();

        // Kỹ thuật Map tương tự như trên, nhưng bổ sung thêm việc fetch tên Lead từ bảng CrmLead
        List<Long> templateIds = interactions.stream().map(CrmMarketingInteraction::getTemplateId).distinct().collect(Collectors.toList());

        // TODO: Chỗ này bác nhớ lấy List<Long> leadIds và call CrmLeadRepository để lấy Map<Long, String> Tên khách hàng nhé!

        Map<Long, CrmTemplate> templateMap = templateRepository.findAllById(templateIds).stream()
                .collect(Collectors.toMap(CrmTemplate::getId, Function.identity()));

        return interactions.stream().map(inter -> {
            CrmTemplate tpl = templateMap.get(inter.getTemplateId());

            return InteractionTimelineResponse.builder()
                    .interactionId(inter.getId())
                    .leadId(inter.getLeadId())
                    .leadName("Khách hàng #" + inter.getLeadId()) // TODO: Đắp tên thật vào đây
                    .campaignId(inter.getCampaignId())
                    .templateId(inter.getTemplateId())
                    .templateName(tpl != null ? tpl.getName() : "Mẫu đã xóa")
                    .channel(tpl != null ? tpl.getChannel() : "UNKNOWN")
                    .interactionType(inter.getInteractionType())
                    .trackingData(inter.getTrackingData())
                    .interactedAt(inter.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }
}
