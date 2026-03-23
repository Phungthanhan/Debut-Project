package org.example.goalinproject.crm.dto.request;
import lombok.Builder;
import lombok.Data;
public class AdaptiveEmailDTO {
    @Data
    public static class PreviewRequest {
        private Long templateId;
    }

    @Data @Builder
    public static class PreviewResponse {
        private String appliedDiscType;
        private String previewSubject;
        private String previewContent;
    }

    @Data
    public static class SendRequest {
        private Long templateId;
        private String customSubject; // Tùy chọn: Sale tự sửa
        private String customContent; // Tùy chọn: Sale tự sửa
    }
}
