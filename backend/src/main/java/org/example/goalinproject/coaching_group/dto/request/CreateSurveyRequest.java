package org.example.goalinproject.coaching_group.dto.request;

import lombok.Data;
import java.util.List;

@Data
public class CreateSurveyRequest {
    private String title;
    private String description;
    private List<QuestionDto> questions;
}
