package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscTestStatsResponse {
    private long totalAttempts;      // Tổng lượt tham gia
    private long completed;          // Số lượt hoàn thành
    private double completionRate;   // Tỷ lệ hoàn thành (%)
    private String popularType;
}
