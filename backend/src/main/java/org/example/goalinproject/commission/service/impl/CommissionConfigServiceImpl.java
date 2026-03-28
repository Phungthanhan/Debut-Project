package org.example.goalinproject.commission.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.commission.dto.request.SavePolicyRequest;
import org.example.goalinproject.commission.dto.response.PolicyResponse;
import org.example.goalinproject.commission.dto.response.SavePolicyResponse;
import org.example.goalinproject.commission.dto.response.TierResponse;
import org.example.goalinproject.commission.service.CommissionConfigService;
import org.example.goalinproject.entity.CommissionPolicy;
import org.example.goalinproject.repository.CommissionPolicyRepository;
import org.example.goalinproject.repository.CommissionPolicyTierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommissionConfigServiceImpl implements CommissionConfigService {

    private final CommissionPolicyRepository policyRepository;
    private final CommissionPolicyTierRepository tierRepository;

    // =========================================================
    // API 4.1: Lấy danh sách Chính sách hoa hồng
    // =========================================================
    @Override
    public List<PolicyResponse> getAllPolicies() {
        return policyRepository.findAll().stream()
                .map(policy -> PolicyResponse.builder()
                        .id(policy.getId())
                        .name(policy.getName())
                        .isActive(policy.getIsActive())
                        .build())
                .toList();
    }

    // =========================================================
    // API 4.2: Tạo hoặc Cập nhật Chính sách
    // =========================================================
    @Override
    @Transactional
    public SavePolicyResponse savePolicy(SavePolicyRequest request) {
        CommissionPolicy policy;

        if (request.getId() != null) {
            policy = policyRepository.findById(request.getId())
                    .orElseThrow(() -> new RuntimeException("Chính sách không tồn tại"));
        } else {
            policy = new CommissionPolicy();
            // Mặc định tạo mới là Active nếu không truyền
            policy.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        }

        policy.setName(request.getName());
        policy.setStartDate(request.getStartDate());
        policy.setEndDate(request.getEndDate());

        if (request.getIsActive() != null) {
            policy.setIsActive(request.getIsActive());
        }

        policy = policyRepository.save(policy);

        return SavePolicyResponse.builder()
                .id(policy.getId())
                .build();
    }

    // =========================================================
    // API 4.3: Lấy cấu hình phần trăm (%) theo Tầng
    // =========================================================
    @Override
    public List<TierResponse> getPolicyTiers(Long policyId) {
        if (!policyRepository.existsById(policyId)) {
            throw new RuntimeException("Chính sách không tồn tại");
        }

        return tierRepository.findByPolicyIdOrderByLevelDepthAsc(policyId).stream()
                .map(tier -> TierResponse.builder()
                        .level(tier.getLevelDepth())
                        .percent(tier.getCommissionPercent())
                        .build())
                .toList();
    }
}
