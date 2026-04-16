package org.example.goalinproject.disc.test.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentStatusResponse {

    private String status; // pending, paid, failed

    @JsonProperty("is_paid")
    private boolean isPaid; // True nếu status = paid (Cờ này giúp Frontend dễ check điều kiện redirect)
}