package org.example.goalinproject.affiliate.service;

import org.example.goalinproject.affiliate.dto.request.KycUpdateRequest;
import org.example.goalinproject.affiliate.dto.request.UpdateKycRequest;
import org.example.goalinproject.affiliate.dto.response.AffiliateProfileResponse;
import org.example.goalinproject.affiliate.dto.response.UpdateKycResponse;

public interface AffiliateProfileService {
    AffiliateProfileResponse getMyProfile(Long userId);
    UpdateKycResponse updateKyc(Long userId, UpdateKycRequest request);
    void updateKycProfile(Long userId, KycUpdateRequest request);
}
