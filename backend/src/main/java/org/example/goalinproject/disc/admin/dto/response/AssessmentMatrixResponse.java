package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class AssessmentMatrixResponse {
    private Long id;
    private String discType;
    private String hollandCodePattern;
    private List<String> recommendedCareers; // Trả về dạng mảng cho Frontend dễ dùng
    private String expertAdvice;
}
