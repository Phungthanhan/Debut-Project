package org.example.goalinproject.class_service_management.dto.request;


import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class GenerateScheduleRequest {
    private LocalDate startDate;        // Ngày bắt đầu
    private LocalTime startTime;        // Giờ bắt đầu (VD: 19:00)
    private LocalTime endTime;          // Giờ kết thúc (VD: 21:00)
    private List<Integer> daysOfWeek;   // Danh sách thứ: 1=Thứ 2, ..., 7=Chủ Nhật
    private Integer sessionCount;       // Số buổi muốn tạo (VD: 12)
    private String roomUrl;
    // 👇 THÊM DÒNG NÀY VÀO
    private String reason;// Link học (nếu có)
}
