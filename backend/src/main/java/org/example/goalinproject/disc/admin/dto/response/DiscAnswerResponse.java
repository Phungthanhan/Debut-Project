package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscAnswerResponse {
    private Long questionId;
    private String questionContent; // Kèm nội dung để Admin dễ đọc

    private Long mostOptionId;
    private String mostOptionContent;

    private Long leastOptionId;
    private String leastOptionContent;
}
