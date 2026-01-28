package org.example.goalinproject.disc.admin.dto.request;

import lombok.Data;
import org.example.goalinproject.disc.enums.DiscAttemptStatus;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class DiscAttemptFilterRequest {
    private Long userId;
    private String keyword;// Lọc theo người làm bài
    private Long templateId;        // (Optional) Lọc theo bài test nào
    private DiscAttemptStatus status; // Lọc trạng thái (SCORED, DRAFT...)

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFrom;     // Từ ngày

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateTo;       // Đến ngày
}
