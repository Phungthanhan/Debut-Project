package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

@Data
public class SaleVerifyRequest {
    private String emailOrPhone;
    private String otpCode;
}
