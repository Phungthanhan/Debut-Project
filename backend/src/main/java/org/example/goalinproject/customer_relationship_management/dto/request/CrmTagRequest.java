package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

@Data
public class CrmTagRequest {
    private String code;  // Bắt buộc, viết liền không dấu (VD: VIP, HOT)
    private String name;  // Tên hiển thị (VD: Khách VIP)
    private String color; // Mã màu HEX (VD: #ef4444)
    private Boolean isActive;
}
