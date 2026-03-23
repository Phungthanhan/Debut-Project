package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class BlueprintResponse {
    private Long id;
    private String name;
    private Boolean isActive;
    // 🔥 Đã xóa defaultPrice
    // 🔥 Thêm list này để nhả về cho Frontend
    private List<String> matchingTags;
}