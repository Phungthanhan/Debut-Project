package org.example.goalinproject.workshop_management.dto.request;

import lombok.Data;

@Data
public class WorkshopContentRequest {
    private String contentDetail;    // Nội dung chi tiết/Giáo trình
    private String thumbnailUrl;    // Hình ảnh quảng bá
    private String materialsUrl;    // Link tài liệu
    private Long feedbackFormId;
}
