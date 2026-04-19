// backend/src/main/java/org/example/goalinproject/coaching_group/dto/request/BookClassRequest.java
package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class BookClassRequest {

    @JsonProperty("availableSlots")
    private List<BookingSlotDto> availableSlots;

    // 🔥 Thêm trường paymentMethod để nhận "WALLET" hoặc "VNPAY" từ Frontend
    @JsonProperty("paymentMethod")
    private String paymentMethod;

    // 🔥 Thêm trường amount để nhận số tiền cọc (Tùy chọn hiển thị log, Backend tự tính lại cho an toàn)
    @JsonProperty("amount")
    private BigDecimal amount;

    // 🔥 Thêm useCredit để dự phòng nếu dùng checkbox giống màn PayFinal
    @JsonProperty("useCredit")
    private Boolean useCredit;

    private String voucherCode;
    private String referralCode;
}