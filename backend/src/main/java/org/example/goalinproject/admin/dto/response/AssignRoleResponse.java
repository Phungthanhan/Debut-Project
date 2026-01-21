package org.example.goalinproject.admin.dto.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignRoleResponse {
    private Long userId;
    private String previousRole;
    private String newRole;
    private Long updatedBy;
    private LocalDateTime updatedAt;
}
