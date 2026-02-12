package org.example.goalinproject.disc.test.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class DiscHistoryResponse {
    private Long id; // attemptId

    @JsonProperty("test_title")
    private String testTitle; // Tên bài test (VD: DISC Tiêu chuẩn)

    @JsonProperty("dominant_type")
    private String dominantType; // Kết quả (VD: "D", "DI", hoặc null nếu chưa nộp)

    private String status; // DRAFT / SUBMITTED

    @JsonProperty("result_level")
    private String resultLevel; // BASIC / FULL

    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}