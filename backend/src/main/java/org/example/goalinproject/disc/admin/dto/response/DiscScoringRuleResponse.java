package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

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
    private String description; // Nên thêm cả description nếu muốn hiện

    // --- [QUAN TRỌNG: THÊM DÒNG NÀY] ---
    // Đây chính là cục JSON chứa thang điểm (norms)
    private Map<String, Object> ruleConfig;
}
