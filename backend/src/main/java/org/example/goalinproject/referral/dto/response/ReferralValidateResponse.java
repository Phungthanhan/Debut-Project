package org.example.goalinproject.referral.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReferralValidateResponse {
    private boolean isValid;
    private String message;
    private String referrerRole; // STUDENT, TEACHER, STAFF
    private String referrerName;
    private Long campaignId;
    private String campaignName;
    private java.math.BigDecimal discountAmount; // Số tiền giảm cho người mua (nếu có)
}