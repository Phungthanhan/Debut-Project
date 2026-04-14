package org.example.goalinproject.workshop_management.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class WorkshopProposalRequest {
    @NotBlank(message = "Tên Workshop không được để trống")
    @Size(max = 150, message = "Tên Workshop không được vượt quá 150 ký tự")
    private String topic;

    @NotBlank(message = "Mô tả không được để trống")
    @Size(max = 1000, message = "Mô tả không được vượt quá 1000 ký tự")
    private String description;
    private String targetAudience;
    private String goals;
    @Size(max = 1000, message = "Đường dẫn tài liệu không được vượt quá 1000 ký tự")
    private String materialsUrl;

    @Size(max = 1000, message = "Đường dẫn ảnh bìa không được vượt quá 1000 ký tự")
    private String thumbnailUrl;
    private String contentDetail;
    private Long feedbackFormId;
    private Long instructorId;
}
