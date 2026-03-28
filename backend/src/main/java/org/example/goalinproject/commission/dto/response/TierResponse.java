package org.example.goalinproject.commission.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class TierResponse {
    private Integer level;
    private BigDecimal percent;
}
