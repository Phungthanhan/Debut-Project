package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TagResponse {
    private Long id;

    @JsonProperty("tagKey")
    private String tagKey;

    @JsonProperty("tagName")
    private String tagName;

    @JsonProperty("isSystem")
    private Boolean isSystem;
}