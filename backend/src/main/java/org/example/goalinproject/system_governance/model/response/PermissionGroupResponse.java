package org.example.goalinproject.system_governance.model.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class PermissionGroupResponse {
    private String group;
    private List<PermissionDetail> permissions;

    @Data
    @Builder
    public static class PermissionDetail {
        private Long id;
        private String code;
        private String name;
        private Boolean isAssigned; // [cite: 364]
    }
}
