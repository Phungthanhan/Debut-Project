package org.example.goalinproject.operating.dto.request;

import lombok.Data;
import org.example.goalinproject.operating.enums.IncidentSeverity;
import org.example.goalinproject.operating.enums.IncidentType;

@Data
public class CreateIncidentRequest {
    private IncidentType type;       // TECHNICAL, TEACHER, STUDENT, OTHER
    private IncidentSeverity severity; // LOW, MEDIUM, HIGH
    private String description;
}
