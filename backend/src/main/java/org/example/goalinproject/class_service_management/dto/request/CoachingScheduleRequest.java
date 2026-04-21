package org.example.goalinproject.class_service_management.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoachingScheduleRequest {
    private LocalDateTime startTime; // Thời gian bắt đầu
    private LocalDateTime endTime;   // Thời gian kết thúc
    private String meetingLink;   // Link Google Meet/Zoom
    // --- THÊM LIST CÁC BUỔI HỌC ---
    private List<SlotRequest> slots;
    private Double cost;
    private Boolean isPaid;
    private String googleEventId;
    private Long OperatorId;

    @Data
    public static class SlotRequest {
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private String topic;
        private String meetingLink;
        private String method;
        private Long sessionId;
    }
}
