package org.example.goalinproject.coachinggroup.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class TriggerMatchingRequest {
    // 🔥 Sửa từ "target_topic" thành "targetTopic" (hoặc xóa luôn @JsonProperty nếu tên biến đã khớp)
    @JsonProperty("targetTopic")
    private String targetTopic;

    @JsonProperty("minGroupSize")
    private int minGroupSize;

    @JsonProperty("maxGroupSize")
    private int maxGroupSize;
}
