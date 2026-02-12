package org.example.goalinproject.operating.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.example.goalinproject.operating.dto.RecapAttachmentDto;

import java.util.List;

@Data
public class PublishRecapRequest {

    // [MỚI] Tiêu đề email/recap
    private String title;

    // [MỚI] Nội dung HTML (Map với 'content_html' từ JSON frontend)
    @JsonProperty("content_html")
    private String contentHtml;

    // Danh sách CC
    @JsonProperty("cc_emails")
    private List<String> ccEmails;

    @JsonProperty("attachments")
    private List<RecapAttachmentDto> attachments;
}