package org.example.goalinproject.operating.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class UpdateRecordingRequest {
    @JsonProperty("recording_url")
    private String recordingUrl;
}
