package org.example.goalinproject.class_service_management.dto.request;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class SearchAvailableInstructorRequest {
    private LocalTime startTime;
    private LocalTime endTime;
    private List<Integer> daysOfWeek; // 1=Mon, 2=Tue...
    private LocalDate startDate; // Ngày bắt đầu dự kiến (để check lịch khóa cụ thể)
    private LocalDate endDate;   // Ngày kết thúc dự kiến
}