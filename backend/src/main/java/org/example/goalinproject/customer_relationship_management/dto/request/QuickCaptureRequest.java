package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class QuickCaptureRequest {
    private Long studentId;
    private Long classId;
    private Integer instructorRating;
    private List<Long> tagIds;
    private String quickNote;
}