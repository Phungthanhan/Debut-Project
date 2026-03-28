package org.example.goalinproject.affiliate.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DownlineResponse {
    private Long userId;
    private String fullName;
    private Integer level;
    private Long totalLeads;
}
