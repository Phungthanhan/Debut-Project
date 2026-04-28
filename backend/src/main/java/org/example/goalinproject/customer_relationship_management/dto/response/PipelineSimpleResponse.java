package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PipelineSimpleResponse {
    private Long id;
    private String name;
    private int activeLeadsCount;
}