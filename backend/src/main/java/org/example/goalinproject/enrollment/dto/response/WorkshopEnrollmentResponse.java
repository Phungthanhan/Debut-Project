package org.example.goalinproject.enrollment.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class WorkshopEnrollmentResponse {
    // 1. Thông tin cơ bản (Từ Class/Service)
    private Long id; // Đây là serviceId (packageId)
    private Long classId; // ID của lớp học thực tế đang mở (để book)
    private String title; // Tên Workshop
    private String description; // Mô tả ngắn
    private BigDecimal price;
    private String thumbnail; // Ảnh bìa marketing

    // 2. Nội dung chuyên sâu (Từ Proposal)
    private String contentDetail; // Giáo trình/Outline
    private String targetAudience; // Đối tượng phù hợp (Nếu có lưu, hoặc dùng description)

    // 3. Thông tin Lịch & Địa điểm (Từ Schedule)
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Double duration; // Số tiếng
    private String platform; // Google Meet / Zoom

    // 4. Trạng thái chỗ ngồi (Tính toán)
    private Integer maxParticipants;
    private Long enrolledCount;
    private Long remainingSlots;
    private String status; // OPEN, FULL, CLOSED

    // 5. Thông tin Giảng viên (Từ InstructorProfile -> User)
    private String instructorName;
    private String instructorAvatar;
    private String instructorBio; // Kinh nghiệm/Chuyên môn
}
