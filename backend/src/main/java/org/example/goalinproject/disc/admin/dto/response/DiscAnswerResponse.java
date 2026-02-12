package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscAnswerResponse {
    private Long questionId;
    private String questionContent;

    private Long mostOptionId;
    private String mostOptionContent;
    private String mostFactor; // [THÊM MỚI]

    private Long leastOptionId;
    private String leastOptionContent;
    private String leastFactor; // [THÊM MỚI]
}
