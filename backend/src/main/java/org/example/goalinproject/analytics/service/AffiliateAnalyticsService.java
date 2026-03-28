package org.example.goalinproject.analytics.service;

import org.example.goalinproject.analytics.dto.response.AffiliateStatsResponse;
import org.example.goalinproject.analytics.dto.response.KpiDefinitionResponse;
import org.example.goalinproject.analytics.dto.response.ManagerDashboardResponse;
import org.example.goalinproject.analytics.dto.response.TrackingResolveResponse;

import java.util.List;

public interface AffiliateAnalyticsService {
    TrackingResolveResponse resolveReferralCode(String code);
    AffiliateStatsResponse getAffiliateDashboardStats(Long userId);
    ManagerDashboardResponse getManagerDashboardStats(Long managerId);
    List<KpiDefinitionResponse> getAllKpiDefinitions();
}
