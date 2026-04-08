package org.example.goalinproject.workshop_management.dto.request;

import lombok.Data;

@Data
public class WorkshopProposalRequest {
    private String topic;
    private String description;
    private String targetAudience;
    private String goals;
    private String thumbnailUrl;
    private String materialsUrl;
    private String contentDetail;
    private Long feedbackFormId;
    private Long instructorId;
}
