package org.example.goalinproject.affiliate.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminAffiliateResponse {
    private Long userId;
    private String fullName;
    private String kycStatus;
}
