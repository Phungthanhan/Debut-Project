package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

@Data
public class SaleInviteRequest {
    private String emailOrPhone; // Tìm user có sẵn dựa trên email/sđt
}