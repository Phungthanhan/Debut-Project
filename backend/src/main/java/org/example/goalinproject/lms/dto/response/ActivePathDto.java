package org.example.goalinproject.lms.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivePathDto {
    private Long pathId;
    private String pathName;
    private LocalDateTime deadlineAt;
    private int progress;
}
