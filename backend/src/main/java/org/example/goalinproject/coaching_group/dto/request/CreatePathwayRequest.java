package org.example.goalinproject.coaching_group.dto.request;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreatePathwayRequest {
    private String name;
    private String targetAgeGroup; // TARGET_9_11 hoặc TARGET_12
    private BigDecimal price;
    private Integer totalSessions;
    private Integer minStudents;
    private Integer maxStudents;

    private Long feedbackFormId;
    private List<PathwaySessionDto> sessions;
}
