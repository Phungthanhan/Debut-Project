// Đường dẫn: src/main/java/org/example/goalinproject/finance/dto/StudentTransactionDto.java
package org.example.goalinproject.finance.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class StudentTransactionDto {
    private String transactionNo;     // Mã giao dịch để học sinh dễ tra cứu (vd: so sánh với email)
    private String serviceName;       // Tên hiển thị thân thiện (vd: "Thanh toán bài Test DISC", "Khóa học Public")
    private String transactionType;   // COACHING_1_1, CLASS, DISC
    private BigDecimal amount;        // Số tiền thực trả
    private BigDecimal originalAmount;// Số tiền gốc (để UI hiển thị gạch ngang nếu có áp voucher)
    private String currency;          // VND
    private LocalDateTime paymentTime;// Thời gian thanh toán thành công
}