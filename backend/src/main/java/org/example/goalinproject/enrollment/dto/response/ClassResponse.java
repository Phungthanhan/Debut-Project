package org.example.goalinproject.enrollment.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.enrollment.enums.EClassType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class ClassResponse {
    private Long id;
    private String title;
    private String thumbnail;
    private BigDecimal price;
    private String status;

    // Info Giảng viên (Giữ lại nếu sau này cần, hiện tại Frontend có thể ẩn)
    private Long instructorId;
    private String instructorName;
    private String instructorAvatar;

    // 🔥 INFO LỊCH HỌC (QUAN TRỌNG)
    private LocalDateTime startDate; // Ngày khai giảng

    // Thêm trường này để hiển thị giờ (VD: "19:30 - 21:00")
    // Backend sẽ tự tính toán dựa trên buổi học đầu tiên
    private String scheduleTime;

    // Info Chỗ ngồi
    private Integer capacity;
    private Integer enrolledCount;
    private Integer remainingSlots;

    private EClassType classType;
}