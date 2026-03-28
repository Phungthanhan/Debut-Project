package org.example.goalinproject.commission.service;

import org.example.goalinproject.commission.dto.request.SavePolicyRequest;
import org.example.goalinproject.commission.dto.response.PolicyResponse;
import org.example.goalinproject.commission.dto.response.SavePolicyResponse;
import org.example.goalinproject.commission.dto.response.TierResponse;

import java.util.List;

public interface CommissionConfigService {
    List<PolicyResponse> getAllPolicies();
    SavePolicyResponse savePolicy(SavePolicyRequest request);
    List<TierResponse> getPolicyTiers(Long policyId);
}
