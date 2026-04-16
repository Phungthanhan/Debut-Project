package org.example.goalinproject.operating.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ConflictWarning {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String conflictWith; // Tên lớp/slot bị trùng
}
