package org.example.goalinproject.workshop_management.dto.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WorkshopClassUpdateRequest {
    private LocalDateTime startDate;

    // [NEW] Workshop diễn ra trong vài tiếng, cần giờ kết thúc để hiển thị trên lịch
    private LocalDateTime endDate;

    // Giá vé (Giữ nguyên)
    private BigDecimal price;

    // [NEW] Thay thế cho "location" cũ. Chứa Link Google Meet/Zoom
    private String meetingUrl;

    // [NEW] Cờ đánh dấu: Link này do Admin tự nhập (true) hay hệ thống tự sinh (false)
    private Boolean isCustomMeetingLink;

    // Số lượng học viên tối đa (Thường update vào Rules, nhưng để đây tiện update luôn)
    private Integer maxStudents;

}
