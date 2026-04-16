package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

@Data
public class ActivityUpdateRequest {
    private String description; // Nội dung sửa
    private Boolean isPinned;   // Trạng thái ghim mới
}