package org.example.goalinproject.coaching_group.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoolHeatmapResponse {
    @JsonProperty("time_slot")
    private String timeSlot;

    @JsonProperty("tag_key")
    private String tagKey;

    @JsonProperty("waiting_count")
    private Long waitingCount;

    // 🔥 BA TRƯỜNG MỚI ĐỂ FRONTEND CHIA TAB/ACCORDION
    @JsonProperty("target_type")
    private String targetType;

    @JsonProperty("pathway_name")
    private String pathwayName;

    @JsonProperty("session_index")
    private Integer sessionIndex;

    @JsonProperty("has_overdue")
    private Boolean hasOverdue;

}