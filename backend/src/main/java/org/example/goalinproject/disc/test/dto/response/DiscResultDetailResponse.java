package org.example.goalinproject.disc.test.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // Quan trọng: Nếu null thì ẩn khỏi JSON response
public class DiscResultDetailResponse {
    private Long id;

    private Map<String, Object> scores; // { "D": 20, "I": 60... }

    @JsonProperty("dominant_type")
    private String dominantType;

    @JsonProperty("chart_data")
    private Map<String, Object> chartData; // Dữ liệu để vẽ biểu đồ

    // Field này chỉ xuất hiện khi Access Level = FULL
    @JsonProperty("detailed_report")
    private Object detailedReport;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("has_holland_test")
    private Boolean hasHollandTest;

    @JsonProperty("linked_survey_id")
    private Long linkedSurveyId;

    // 🔥 ĐÃ THÊM: Biến này dùng để chứa Link PDF báo cáo DISC
    @JsonProperty("pdf_url")
    private String pdfUrl;
}
