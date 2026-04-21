// backend/src/main/java/org/example/goalinproject/enrollment/dto/request/BookingRequest.java
package org.example.goalinproject.enrollment.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull; // Cần import validation
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {

    // 🛡️ LỚP BẢO VỆ 1: Validation & Mapping
    @NotNull(message = "ID lớp học không được để trống") // Chặn null ngay từ cửa
    @JsonProperty("classId") // Map chính xác tên trường JSON
    private Long classId;

    @JsonProperty("type")
    private String type;

    @JsonProperty("voucherCode")
    private String voucherCode;

    @JsonProperty("referralCode")
    private String referralCode;

    // 🔥 THÊM TRƯỜNG NÀY ĐỂ HỨNG YÊU CẦU THANH TOÁN TỪ FRONTEND (VNPAY / WALLET)
    @JsonProperty("paymentMethod")
    private String paymentMethod;
}