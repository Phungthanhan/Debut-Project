package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WithdrawResponse {
    @JsonProperty("withdraw_id")
    private Long withdrawId;

    private String status;
}