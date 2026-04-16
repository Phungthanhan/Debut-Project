package org.example.goalinproject.system_governance.service;

import org.example.goalinproject.system_governance.dto.request.RecoveryRequest;

public interface MasterRecoveryService {
    String executeForceRecovery(RecoveryRequest request);
}