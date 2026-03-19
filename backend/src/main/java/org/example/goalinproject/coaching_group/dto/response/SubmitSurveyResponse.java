package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class SubmitSurveyResponse {
    @JsonProperty("new_tags_assigned")
    private List<String> newTagsAssigned;
}
