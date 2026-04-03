package org.example.goalinproject.customer_relationship_management.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class CrmTagResponse {
    private Long id;
    private String code;
    private String name;
    private String color;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
