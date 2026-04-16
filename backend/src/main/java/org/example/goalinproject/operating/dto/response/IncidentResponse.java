package org.example.goalinproject.operating.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.goalinproject.operating.enums.IncidentSeverity;
import org.example.goalinproject.operating.enums.IncidentType;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidentResponse {

    private Long id;

    // Loại sự cố: TECHNICAL, TEACHER, STUDENT, OTHER
    private IncidentType type;

    // Mức độ: LOW, MEDIUM, HIGH
    private IncidentSeverity severity;

    // Mô tả chi tiết
    private String description;

    // Thời gian tạo
    // Map sang JSON là "created_at" để khớp với Frontend
    @JsonProperty("created_at")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
}
