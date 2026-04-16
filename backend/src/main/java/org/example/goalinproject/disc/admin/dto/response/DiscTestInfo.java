package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscTestInfo {
    private Long id;
    private String title;
    private String description;
    // Thêm các trường khác nếu cần hiển thị khi preview (VD: thời gian làm bài...)
}
