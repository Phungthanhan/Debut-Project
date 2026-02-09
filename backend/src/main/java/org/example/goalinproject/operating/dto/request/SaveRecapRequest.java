package org.example.goalinproject.operating.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.example.goalinproject.operating.dto.RecapAttachmentDto;

import java.util.List;

@Data
public class SaveRecapRequest {
    @JsonProperty("title")
    private String title;

    @JsonProperty("content_html")
    private String contentHtml;

    @JsonProperty("attachments")
    private List<RecapAttachmentDto> attachments;
}
