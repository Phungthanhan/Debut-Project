package org.example.goalinproject.referral.dto.request;

import lombok.Data;

@Data
public class ReferralValidateRequest {
    private String referralCode;
    private Long classId;
}