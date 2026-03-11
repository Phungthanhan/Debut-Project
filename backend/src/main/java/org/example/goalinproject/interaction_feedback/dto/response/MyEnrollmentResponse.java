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
    private Long classId;
    private String classTitle;
    private String classThumbnail;
    private BigDecimal classPrice;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String instructorName;
    private String zaloGroupLink;
    private String meetingUrl;
    private Long classTypeId;
    private Long feedbackFormId;
}
