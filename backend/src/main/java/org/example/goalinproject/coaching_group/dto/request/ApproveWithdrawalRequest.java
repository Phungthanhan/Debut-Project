package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ApproveWithdrawalRequest {
    @JsonProperty("tx_code")
    private String txCode;

    private String note;
}