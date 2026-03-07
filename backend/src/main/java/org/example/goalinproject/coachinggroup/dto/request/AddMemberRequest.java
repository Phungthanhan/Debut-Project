package org.example.goalinproject.coachinggroup.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AddMemberRequest {
    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("payment_status")
    private String paymentStatus; // FULL_PAID, DEPOSIT_ONLY
}
