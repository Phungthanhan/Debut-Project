package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WonLeadExportResponse {
    private Long leadId;
    private String studentName;
    private String phone;
    private Long saleId;

    // Doanh thu thực tế và Mã giao dịch để kế toán đối soát (Reconciliation)
    private BigDecimal actualRevenue;
    private String transactionCode;

    private LocalDateTime closingDate; // Ngày chốt deal thành công
    private String utmSource;
}
