package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import org.example.goalinproject.disc.enums.DiscQuestionStatus;
import java.util.List;

@Data
@Builder
public class DiscQuestionResponse {
    private Long id;
    private String code;
    private String content;
    private Integer orderIndex;
    private Boolean required;
    private DiscQuestionStatus status;
    private List<DiscOptionResponse> options; // <--- Chứa danh sách option
}
