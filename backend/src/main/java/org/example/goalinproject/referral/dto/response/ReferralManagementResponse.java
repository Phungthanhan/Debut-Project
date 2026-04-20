package org.example.goalinproject.referral.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReferralManagementResponse {
    private Long id;
    private String code;
    private String ownerName;
    private String ownerRole;
    private String ownerStatus; // ACTIVE, SUSPENDED...
    private Boolean isActive;
    private Integer usageCount;
    private Long pendingCount;
    private Long successCount;
    private Long cancelledCount;
}