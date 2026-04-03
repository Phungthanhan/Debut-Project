package org.example.goalinproject.lms.dto.request;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SubmitGradeRequest {
    private BigDecimal essayScore; // Điểm chấm cho phần tự luận
    private String feedback;       // Lời nhận xét của chuyên gia
}