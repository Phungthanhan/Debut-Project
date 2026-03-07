package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HollandQuestionClientResponse {
    private Long id;
    private String content;
}
