package org.example.goalinproject.disc.admin.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
public class AdminUpdateReportRequest {

    @JsonProperty("human_edited_content")
    private Map<String, Object> humanEditedContent;

    // "save_draft" hoặc "publish"
    private String action;
}
