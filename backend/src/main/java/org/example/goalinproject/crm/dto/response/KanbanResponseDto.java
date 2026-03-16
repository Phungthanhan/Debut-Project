// src/main/java/org/example/goalinproject/crm/dto/KanbanResponseDto.java
package org.example.goalinproject.crm.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class KanbanResponseDto {
    private List<KanbanStageDto> stages;

    @Data
    @Builder
    public static class KanbanStageDto {
        private String code;          // VD: "NEW", "CONTACTING"
        private String name;          // VD: "Mới tạo", "Đang liên hệ"
        private Long totalCards;      // Tổng số thẻ thực tế trong DB của cột này
        private String nextCursor;    // Dùng để load thêm khi cuộn chuột
        private List<KanbanCardDto> cards;
    }

    @Data
    @Builder
    public static class KanbanCardDto {
        private Long id;              // ID của Lead
        private String studentName;
        private String avatar;
        private Integer totalScore;
        private String leadType;      // HOT, WARM, COLD
        private List<TagDto> tags;
        private String slaStatus;     // NORMAL, WARNING, VIOLATED
        private Integer version;      // 🔥 Optimistic Locking
    }

    @Data
    @Builder
    public static class TagDto {
        private Long id;
        private String name;
        private String color;
    }
}