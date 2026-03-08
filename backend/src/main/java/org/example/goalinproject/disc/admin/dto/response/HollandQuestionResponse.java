package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class HollandQuestionResponse {
    private Long id;
    private String content;
    private String riasecCategory;
    private Boolean isActive;
    private Instant createdAt;
}
