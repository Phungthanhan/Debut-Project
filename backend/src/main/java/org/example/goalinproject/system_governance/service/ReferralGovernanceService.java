package org.example.goalinproject.system_governance.service;

import org.example.goalinproject.common.response.ResponseObject;
import org.example.goalinproject.system_governance.dto.request.CampaignRequest;
import org.example.goalinproject.system_governance.dto.request.RewardRuleRequest;

public interface ReferralGovernanceService {
    ResponseObject<?> getReferralCodes(String search, Boolean isActive, int page, int limit);
    ResponseObject<?> toggleReferralCode(Long id);

    ResponseObject<?> getCampaigns(Boolean isActive, int page, int limit);
    ResponseObject<?> createCampaign(CampaignRequest request);
    ResponseObject<?> updateCampaign(Long id, CampaignRequest request);
    ResponseObject<?> deleteCampaign(Long id);

    ResponseObject<?> getRewardRules(Long campaignId);
    ResponseObject<?> updateRewardRule(Long id, RewardRuleRequest request);

    // Reports
    ResponseObject<?> getRevenueSummary(String from, String to, String groupBy);
    ResponseObject<?> getTopReferrers(int limit, String period);
    ResponseObject<?> getConversionRate(String from, String to);
    ResponseObject<?> deleteRewardRule(Long id);
    ResponseObject<?> createRewardRule(RewardRuleRequest request);
    byte[] exportReferralCsv(String campaignId, String fromDate, String toDate);

}