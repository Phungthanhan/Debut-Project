package org.example.goalinproject.affiliate.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AdminAffiliateDetailResponse {
    private Long userId;
    private Long parentId;
    private String fullName;
    private String phone;
    private String idCardNumber;
    private String taxCode;
    private String kycStatus;
    private LocalDateTime tosAcceptedAt;
    private LocalDateTime joinedAt;
}
