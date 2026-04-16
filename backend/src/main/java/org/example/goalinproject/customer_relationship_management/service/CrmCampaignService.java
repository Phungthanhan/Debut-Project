package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.customer_relationship_management.dto.request.CrmCampaignSaveRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CampaignChartDto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface CrmCampaignService {
    List<Map<String, Object>> getAllCampaigns();

    Map<String, Object> getCampaignDetail(Long id);

    Map<String, Object> saveCampaign(CrmCampaignSaveRequest request);

    Map<String, Object> updateCampaign(Long id, CrmCampaignSaveRequest request);

    Map<String, Object> toggleCampaign(Long id, Boolean isActive);

    Map<String, Object> getCampaignPerformance(Long id);

    Map<String, Object> cloneCampaign(Long id);

    List<CampaignChartDto> getCampaignAnalyticsChart(Long campaignId, LocalDate startDate, LocalDate endDate);

    void cancelEnrollment(Long campaignId, Long enrollmentId);

    // Lấy danh sách khách hàng bị lỗi
    List<Map<String, Object>> getFailedEnrollments(Long campaignId);

    void deleteCampaign(Long id);
}