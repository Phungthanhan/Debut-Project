package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;
import java.util.Set;

@Data
public class PipelineAssignRequest {
    private Set<Long> pipelineIds;
}
