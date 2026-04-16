package org.example.goalinproject.class_preparation.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CreateNoteRequest {

    private String content;

    @JsonProperty("note_type")
    private String noteType; // "PEDAGOGICAL" hoặc "SALES_LEAD"

    @JsonProperty("is_private")
    private Boolean isPrivate; // Default should be true
}
