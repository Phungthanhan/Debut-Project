package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

@Data
public class AffiliateVerifyAddRequest {
    private String studentIdentifier;
    private String otpCode;
    private Long serviceId; // Dịch vụ CTV đang muốn tư vấn
}
