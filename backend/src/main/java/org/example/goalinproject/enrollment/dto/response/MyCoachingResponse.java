package org.example.goalinproject.enrollment.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class MyCoachingResponse {
    private Long id;
    private String title;
    private String description;

    // Mentor info
    private Long instructorId;
    private String instructorName;
    private String instructorAvatar;

    // Thời gian và phòng học
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String meetingLink;

    // Trạng thái (Sắp diễn ra, Đã hoàn thành...)
    private String status;

    // Check xem đã thanh toán chưa
    private Boolean isPaid;
    private List<MyCoachingSlotResponse> slots;
    private Long feedbackFormId;
}