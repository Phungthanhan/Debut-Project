package org.example.goalinproject.enrollment.model.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ClassResponse {
    private Long id;
    private String title;
    private String thumbnail;
    private BigDecimal price;
    private String status; // OPEN, CONFIRMED...

    // Info Giảng viên
    private Long instructorId;
    private String instructorName;
    private String instructorAvatar;

    // Info Lịch học
    private LocalDateTime startDate;
    private String scheduleDesc; // VD: "Thứ 2, 4 (19:30)"

    // Info Chỗ ngồi
    private Integer capacity;
    private Integer enrolledCount;
    private Integer remainingSlots;
}