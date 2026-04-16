package org.example.goalinproject.system_governance.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class InviteAdminRequest {
    private String email;
    private List<Long> roleIds;
}

