package org.example.goalinproject.referral.dto.request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ReferralConfigDto {
    private Boolean enableStudent;
    private Boolean enableInstructor;
    private BigDecimal studentRewardCash;
    private BigDecimal instructorRewardPoint;
}