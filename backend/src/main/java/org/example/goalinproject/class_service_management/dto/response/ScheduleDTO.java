package org.example.goalinproject.class_service_management.dto.response; // 👈 Chú ý package response

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScheduleDTO {
    private Long id;
    private String title;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String meetingUrl;
    // 👇 HAI TRƯỜNG MỚI CẦN THÊM VÀO ĐÂY (Để hiển thị ô màu xám)
    private Long classId;
    private String classTitle;   // Tên lớp (VD: Java Backend K15)
    private String classStatus;  // Trạng thái (VD: OPEN, CLOSED)
}