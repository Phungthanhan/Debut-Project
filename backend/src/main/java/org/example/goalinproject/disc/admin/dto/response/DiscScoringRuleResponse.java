package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class DiscScoringRuleResponse {
    private Long id;
    private Integer version;
    private Boolean isActive;
    private LocalDateTime createdAt; // Thêm ngày tạo để biết rule này cũ hay mới
}
