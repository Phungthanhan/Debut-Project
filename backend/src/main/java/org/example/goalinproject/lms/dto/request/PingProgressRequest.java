package org.example.goalinproject.lms.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PingProgressRequest {
    // Tổng thời lượng của video (tính bằng giây) do Frontend gửi lên
    private Integer totalDurationInSeconds;
}