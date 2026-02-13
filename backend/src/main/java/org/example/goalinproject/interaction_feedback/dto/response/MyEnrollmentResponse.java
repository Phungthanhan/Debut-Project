package org.example.goalinproject.interaction_feedback.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class MyEnrollmentResponse {
    private Long id;              // ID của enrollment
    private String status;        // Trạng thái đăng ký
    private LocalDateTime enrolledAt;

    // Chỉ lấy những thông tin Class cần thiết
    private Long classId;
    private String classTitle;
    private String classThumbnail;
    private BigDecimal classPrice;
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    // Thông tin Instructor (nếu cần)
    private String instructorName;
}
