package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.coaching_group.dto.request.PathwaySessionDto;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class PathwayDetailResponse {
    private Long id;
    private String name;
    private String targetAgeGroup;
    private BigDecimal price;
    private Integer totalSessions;
    private Integer minStudents;
    private Integer maxStudents;
    private Boolean isActive;
    private Long feedbackFormId;
    private List<PathwaySessionDto> sessions;
}
