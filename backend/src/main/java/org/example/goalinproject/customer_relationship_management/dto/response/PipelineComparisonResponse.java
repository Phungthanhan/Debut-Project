package org.example.goalinproject.customer_relationship_management.dto.response;

import java.math.BigDecimal;

public record PipelineComparisonResponse(
        String pipelineName,
        Long totalLeads,
        BigDecimal totalRevenue
) {}
