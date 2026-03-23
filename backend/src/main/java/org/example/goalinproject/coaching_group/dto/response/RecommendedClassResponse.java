package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class RecommendedClassResponse {
    private Long id;

    @JsonProperty("blueprintId") // Đổi sang camelCase cho Frontend JS dễ đọc
    private Long blueprintId;

    @JsonProperty("name") // Đổi từ class_name thành name
    private String name;

    @JsonProperty("defaultPrice") // Thêm giá tiền
    private BigDecimal defaultPrice;

    @JsonProperty("matchScore") // Thêm tỷ lệ phù hợp
    private Integer matchScore;

    @JsonProperty("matchedTags") // Đổi từ required_tags
    private List<String> matchedTags;

    private String description;

    private String thumbnail;
}