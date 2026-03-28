package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.Set;

@Data
@Builder
public class StaffStatusResponse {
    private Long userId;
    // Có thể bổ sung fullName bằng cách JOIN sang bảng users/student_profiles
    private Integer maxLeadsCapacity;
    private Integer currentLeadsCount;
    private Boolean isAutoReceive;
    private Set<Long> allowedPipelineIds;
}
