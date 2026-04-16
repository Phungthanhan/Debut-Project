package org.example.goalinproject.disc.admin.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class CreateAssessmentMatrixRequest {

    @NotBlank(message = "DISC Type không được để trống (VD: D, DI, S...)")
    private String discType;

    @NotBlank(message = "Holland Code Pattern không được để trống (VD: E%, %I%)")
    private String hollandCodePattern;

    @NotEmpty(message = "Danh sách nghề nghiệp gợi ý không được rỗng")
    private List<String> recommendedCareers; // Frontend truyền lên mảng ["Giám đốc", "Quản lý"]

    private String expertAdvice; // Có thể null
}
