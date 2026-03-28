package org.example.goalinproject.affiliate.service;

import org.example.goalinproject.affiliate.dto.request.SuspendAffiliateRequest;
import org.example.goalinproject.affiliate.dto.request.UpdateKycStatusRequest;
import org.example.goalinproject.affiliate.dto.response.AdminAffiliateDetailResponse;
import org.example.goalinproject.affiliate.dto.response.AdminAffiliateResponse;
import org.example.goalinproject.affiliate.dto.response.DownlineResponse;
import org.example.goalinproject.common.response.PagedResponse;

import java.util.List;

public interface AffiliateNetworkService {
    List<DownlineResponse> getMyDownline(Long userId);
    PagedResponse<AdminAffiliateResponse> getAffiliatesForAdmin(int page, int size, String status);
    // Thêm 2 dòng này vào interface hiện tại
    AdminAffiliateDetailResponse getAffiliateDetailForAdmin(Long id);
    void updateKycStatus(Long id, UpdateKycStatusRequest request, Long adminId);
    void suspendAffiliate(Long id, SuspendAffiliateRequest request, Long adminId);
}