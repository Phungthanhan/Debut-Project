package org.example.goalinproject.class_preparation.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AIAdvisorRequest {
    // Có thể null (Nếu null -> Backend tự hiểu là phân tích tổng quan)
    @JsonProperty("focus_problem")
    private String focusProblem;

    // Có thể null (Nếu null -> Backend mặc định là "Professional")
    private String tone;
    @JsonProperty("force_update")
    private Boolean forceUpdate;// "INSPIRING", "STRICT", "FUNNY" (Optional)
}
