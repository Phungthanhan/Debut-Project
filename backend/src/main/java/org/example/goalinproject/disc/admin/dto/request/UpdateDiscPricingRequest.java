package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.goalinproject.disc.enums.AccessLevel;

import java.math.BigDecimal;

@Data
public class UpdateDiscPricingRequest {

    @NotNull(message = "Access Level là bắt buộc")
    private AccessLevel accessLevel; // OPEN, INTERNAL, PRIVATE_LINK

    @Min(value = 0, message = "Giá tiền không được âm")
    private BigDecimal price;
}
