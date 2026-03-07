package org.example.goalinproject.disc.admin.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class UpdateAssessmentMatrixRequest {
    // Không dùng @NotBlank để hỗ trợ Partial Update (Sửa gì gửi nấy)
    private String discType;
    private String hollandCodePattern;
    private List<String> recommendedCareers;
    private String expertAdvice;
}
