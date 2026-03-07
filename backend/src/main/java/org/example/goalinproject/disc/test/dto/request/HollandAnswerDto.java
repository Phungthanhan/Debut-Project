package org.example.goalinproject.disc.test.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HollandAnswerDto {
    @NotNull(message = "ID câu hỏi không được để trống")
    private Long questionId;

    @NotNull(message = "Điểm số không được để trống")
    @Min(value = 1, message = "Điểm thấp nhất là 1")
    @Max(value = 5, message = "Điểm cao nhất là 5")
    private Integer score;
}
