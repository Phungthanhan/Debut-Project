package org.example.goalinproject.customer_relationship_management.dto.request;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class ActivityCreateRequest {
    private String actionType; // NOTE, CALL, MEETING, SYSTEM_LOG
    private String outcome;    // (Tùy chọn) SUCCESS, FAILED...
    private String description; // Nội dung chính
    private Boolean isPinned;  // (Tùy chọn) Có ghim luôn lúc tạo không
    private Map<String, Object> metadata; // (Tùy chọn) Lưu data máy móc
    private LocalDateTime nextActionAt;
    private String nextActionNote;
}
