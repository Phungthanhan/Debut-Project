package org.example.goalinproject.affiliate.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CreateRootAffiliateResponse {
    private Long userId;
    private String email;
    private String generatedReferralCode;
}