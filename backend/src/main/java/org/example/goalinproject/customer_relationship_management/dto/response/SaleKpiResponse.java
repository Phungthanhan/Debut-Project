package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class SaleKpiResponse {
    private BigDecimal target;
    private BigDecimal actual;
    private Double percentage;
}
