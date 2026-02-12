package org.example.goalinproject.referral.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ReferralLeadResponse {
    private Long studentId;
    private String studentName;
    private String classTitle;
    private String leadStatus; // NEW, PAID, CANCELLED, PENDING
    private BigDecimal amount;
    private LocalDateTime createdAt;
}