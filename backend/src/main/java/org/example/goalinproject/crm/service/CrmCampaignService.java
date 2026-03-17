package org.example.goalinproject.crm.service;

import org.example.goalinproject.crm.dto.request.SendBulkRequestDto;

public interface CrmCampaignService {
    void processBulkEmailAsync(SendBulkRequestDto request, String jobId);
}
