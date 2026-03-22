package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class AdminWithdrawalResponse {
    @JsonProperty("withdraw_id")
    private Long withdrawId;

    @JsonProperty("user_id")
    private Long userId;

    // 🔥 Bổ sung tên người dùng (lấy từ bảng User)
    @JsonProperty("full_name")
    private String fullName;

    private BigDecimal amount;

    private String status;

    @JsonProperty("bank_name")
    private String bankName;

    @JsonProperty("account_number")
    private String accountNumber;

    // 🔥 Bổ sung tên chủ thẻ (lấy từ request rút tiền)
    @JsonProperty("account_name")
    private String accountName;

    // 🔥 Bổ sung ghi chú/mã giao dịch của Admin để hiển thị ở cột Thao tác
    @JsonProperty("admin_note")
    private String adminNote;

    @JsonProperty("created_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    // Cờ cảnh báo gian lận (Rút siêu tốc, số dư ảo, clone STK)
    @JsonProperty("fraud_flags")
    private List<String> fraudFlags;
}