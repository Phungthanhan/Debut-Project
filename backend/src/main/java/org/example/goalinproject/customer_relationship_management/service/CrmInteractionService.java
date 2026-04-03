package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.response.InteractionTimelineResponse;

import java.util.List;

public interface CrmInteractionService {
    List<InteractionTimelineResponse> getLeadInteractions(Long leadId);
    List<InteractionTimelineResponse> getCampaignInteractions(Long campaignId);

}
