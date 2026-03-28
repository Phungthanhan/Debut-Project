package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

@Data
public class BulkToggleRequest {
    private Boolean isAutoReceive; // true: Bật nhận số, false: Tắt nhận số
}