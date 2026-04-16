package org.example.goalinproject.coaching_group.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class QuestionDto {
    private String questionText;
    private String questionType; // VD: SINGLE_CHOICE
    private Integer orderIndex;
    private List<OptionDto> options;
}
