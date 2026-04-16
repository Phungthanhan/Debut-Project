package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CreateTagRequest {
    @JsonProperty("tagKey")
    private String tagKey;

    @JsonProperty("tagName")
    private String tagName;

    @JsonProperty("isSystem")
    private Boolean isSystem;
}
