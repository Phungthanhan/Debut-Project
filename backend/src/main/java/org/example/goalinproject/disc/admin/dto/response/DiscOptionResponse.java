package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscOptionResponse {
    private Long id;
    private String content;
    private String discFactor; // D, I, S, C
    private Integer weight;
}
