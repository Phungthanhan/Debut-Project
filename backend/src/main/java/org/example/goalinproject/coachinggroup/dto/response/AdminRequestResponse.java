package org.example.goalinproject.coachinggroup.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class AdminRequestResponse {
    @JsonProperty("request_id")
    private Long requestId;

    @JsonProperty("user_id") // Thêm ID để Admin dễ click vào xem profile
    private Long userId;

    @JsonProperty("user_name") // Tên hiển thị
    private String userName;

    @JsonProperty("email") // Email để liên hệ nếu cần
    private String email;

    private String topic;
    private String level;

    private List<String> slots;

    @JsonProperty("waiting_days")
    private long waitingDays; // Quan trọng: Đã chờ bao nhiêu ngày rồi?

    private String status;
}