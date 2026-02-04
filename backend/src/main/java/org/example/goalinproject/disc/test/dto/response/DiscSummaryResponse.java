package org.example.goalinproject.disc.test.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscSummaryResponse {
    @JsonProperty("total_tests")
    private long totalTests; // Dùng long vì hàm count trả về long

    @JsonProperty("latest_result")
    private DiscLatestResultResponse latestResult;
}