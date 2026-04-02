package org.example.goalinproject.lms.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class SubmitQuizResponse {
    private BigDecimal score;

    @JsonProperty("total_correct")
    private Integer totalCorrect;

    @JsonProperty("is_passed")
    private Boolean isPassed;

    // 🌟 ĐÃ THÊM: Để Frontend biết bài nộp đang chờ duyệt hay đã chấm xong
    private String status;
}