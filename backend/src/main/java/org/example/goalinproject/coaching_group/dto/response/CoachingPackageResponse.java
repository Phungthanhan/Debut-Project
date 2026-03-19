package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CoachingPackageResponse {
    private Long id;
    private String name;
    private Integer credits;
    private BigDecimal price;
}