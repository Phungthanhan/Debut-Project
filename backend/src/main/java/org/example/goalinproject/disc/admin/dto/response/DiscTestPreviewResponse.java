package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class DiscTestPreviewResponse {
    private DiscTestInfo template;
    private List<DiscQuestionResponse> questions;
}
