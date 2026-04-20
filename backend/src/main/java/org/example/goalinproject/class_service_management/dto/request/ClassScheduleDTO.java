package org.example.goalinproject.class_service_management.dto.request;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassScheduleDTO {
    private Long id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
