package org.example.goalinproject.coachinggroup.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateDepositRequest {
    @JsonProperty("requestId") // 🔥 Ép Jackson đọc đúng key này từ Frontend
    private Long requestId;

    @JsonProperty("amount")
    private BigDecimal amount;

    @JsonProperty("bankCode")
    private String bankCode;
}
