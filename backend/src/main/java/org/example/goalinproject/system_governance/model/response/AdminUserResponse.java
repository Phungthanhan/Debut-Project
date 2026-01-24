package org.example.goalinproject.system_governance.model.response;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class AdminUserResponse {
    private Long id;
    private String email;
    private String fullName;
    private String status;
    private List<String> roles;
    private LocalDateTime lastLogin;
}
