package org.example.goalinproject.disc.test.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class DiscQuestionResponse {
    private Long id;
    private String content;
    private Integer orderIndex; // Để frontend sắp xếp nếu cần
    private List<DiscOptionResponse> options;
}