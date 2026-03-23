package org.example.goalinproject.crm.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class QuickCaptureRequestDto {
    @NotNull(message = "ID học viên không được để trống")
    private Long studentId;

    @NotNull(message = "ID lớp học không được để trống")
    private Long classId;

    @NotNull(message = "Vui lòng đánh giá mức độ quan tâm")
    @Min(value = 1, message = "Đánh giá tối thiểu là 1 sao")
    @Max(value = 5, message = "Đánh giá tối đa là 5 sao")
    private Integer instructorRating;

    // 🌟 ĐÃ SỬA: Đổi từ List<Long> tagIds sang List<String> tags
    private List<String> tags;

    private String quickNote;
}