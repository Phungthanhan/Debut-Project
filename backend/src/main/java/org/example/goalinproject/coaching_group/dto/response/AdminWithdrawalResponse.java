package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AdminWithdrawalResponse {
    @JsonProperty("withdraw_id")
    private Long withdrawId;

    @JsonProperty("user_id")
    private Long userId;

    private BigDecimal amount;

    private String status;

    // Bổ sung thêm Bank Info để Admin CMS dễ nhìn khỏi cần bấm vào chi tiết
    @JsonProperty("bank_name")
    private String bankName;

    @JsonProperty("account_number")
    private String accountNumber;

    @JsonProperty("created_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
