package org.example.goalinproject.affiliate.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AffiliateProfileResponse {
    private Long userId;
    private String rank;
    private String kycStatus;
    private String referralLink;
}
