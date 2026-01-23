package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscTestStatsResponse {
    private long totalAttempts;   // Tổng số lượt tham gia
    private long completed;       // Số lượt đã hoàn thành (status = scored)
    private String averageType;   // Nhóm tính cách phổ biến nhất (D, I, S, C)
}
