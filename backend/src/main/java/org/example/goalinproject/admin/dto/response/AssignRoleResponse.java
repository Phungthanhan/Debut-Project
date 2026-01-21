package org.example.goalinproject.admin.dto.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class AssignRoleResponse {
    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("previous_role")
    private String previousRole;

    @JsonProperty("new_role")
    private String newRole;

    @JsonProperty("updated_by")
    private Long updatedBy;

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}
