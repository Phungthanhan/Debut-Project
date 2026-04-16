package org.example.goalinproject.referral.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ReferralCodeResponse {
    private String code;
    private Boolean isActive;
    private String ownerRole;
    private LocalDateTime createdAt;
}