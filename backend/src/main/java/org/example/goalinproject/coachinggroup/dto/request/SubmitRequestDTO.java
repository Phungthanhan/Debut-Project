package org.example.goalinproject.coachinggroup.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty; // 🔥 Import cái này
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmitRequestDTO {

    @JsonProperty("serviceId") // 🔥 Ép Backend đọc đúng key này từ JSON
    private Long serviceId;

    @JsonProperty("topicInterest")
    private String topicInterest;

    @JsonProperty("painPoints")
    private String painPoints;

    @JsonProperty("currentLevel")
    private String currentLevel;

    @JsonProperty("priorityFactor")
    private String priorityFactor;

    @JsonProperty("availabilitySlots") // 🔥 Quan trọng nhất là cái này
    private List<String> availabilitySlots;
}