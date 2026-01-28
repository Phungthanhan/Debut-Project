package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class DiscScoringRuleResponse {
    private Long id;
    private Integer version;


    // [THÊM TRƯỜNG NÀY]
    private String type;

    private Boolean isActive;
    private LocalDateTime createdAt;

    // Có thể thêm name/description nếu muốn hiển thị thêm
    private String name;
}
