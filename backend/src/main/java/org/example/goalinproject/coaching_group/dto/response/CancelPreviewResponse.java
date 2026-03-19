package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CancelPreviewResponse {
    @JsonProperty("totalPaid")
    private BigDecimal totalPaid;      // Tổng tiền học sinh đã đóng (Cọc hoặc Cả khóa)

    @JsonProperty("feeAmount")
    private BigDecimal feeAmount;      // Số tiền bị phạt/khấu trừ

    @JsonProperty("refundAmount")
    private BigDecimal refundAmount;   // Số tiền thực nhận sẽ được hoàn vào Ví Refund

    @JsonProperty("appliedRule")
    private String appliedRule;        // Tên luật đang được áp dụng (Để show cho user hiểu vì sao bị trừ)
}
