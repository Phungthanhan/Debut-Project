package org.example.goalinproject.affiliate.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResolveReferralResponse {
    private Long sponsorUserId;
    private String sponsorName;
    private String sponsorRank;
}
