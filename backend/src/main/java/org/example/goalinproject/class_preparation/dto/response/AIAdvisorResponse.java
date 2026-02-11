package org.example.goalinproject.class_preparation.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AIAdvisorResponse {
    @JsonProperty("suggestion_content")
    private String suggestionContent;

    @JsonProperty("cached") // Frontend đang đợi field "cached" (hoặc is_cached tùy bạn thống nhất)
    private boolean isCached;       // True nếu lấy từ DB (không tốn tiền API)
}
