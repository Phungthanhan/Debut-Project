package org.example.goalinproject.crm.service;

import org.example.goalinproject.crm.dto.request.AdaptiveEmailDTO;
import org.example.goalinproject.crm.dto.response.DiscSuggestionResponse;
import org.example.goalinproject.entity.CrmActivity;

import java.util.List;

public interface CrmAdaptiveService {
    DiscSuggestionResponse getDiscSuggestion(Long leadId);
    AdaptiveEmailDTO.PreviewResponse previewEmail(Long leadId, AdaptiveEmailDTO.PreviewRequest request);
    void sendEmail(Long leadId, AdaptiveEmailDTO.SendRequest request);
    List<CrmActivity> getActivities(Long leadId);
}
