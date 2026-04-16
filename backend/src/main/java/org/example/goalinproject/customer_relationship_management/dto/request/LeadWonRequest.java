package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class LeadWonRequest {
    private BigDecimal actualRevenue;
    private String transactionCode;
}
