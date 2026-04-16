package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class LeadStageUpdateRequest {
    private Long stageId;
    private BigDecimal actualRevenue;
    private String transactionCode;
    private Long lostReasonId;

    // Thêm ghi chú nếu bác muốn lưu lại note của Sale lúc kéo thẻ
    private String note;
}
