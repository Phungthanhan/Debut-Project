package org.example.goalinproject.affiliate.service;

import org.example.goalinproject.affiliate.dto.request.CreateRootAffiliateRequest;
import org.example.goalinproject.affiliate.dto.request.RegisterAffiliateRequest;
import org.example.goalinproject.affiliate.dto.response.CreateRootAffiliateResponse;
import org.example.goalinproject.affiliate.dto.response.ResolveReferralResponse;
import org.example.goalinproject.user.dto.response.UserResponse;

public interface AffiliateOnboardingService {
    ResolveReferralResponse resolveReferralCode(String code);
    UserResponse registerAffiliateDownline(RegisterAffiliateRequest request);
    CreateRootAffiliateResponse createRootAffiliate(CreateRootAffiliateRequest request);
}
