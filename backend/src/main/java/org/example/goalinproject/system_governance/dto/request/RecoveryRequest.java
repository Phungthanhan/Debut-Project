package org.example.goalinproject.system_governance.dto.request;

import lombok.Data;

@Data
public class RecoveryRequest {
    private String key;
    private String email;
}