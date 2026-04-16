package org.example.goalinproject.system_governance.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.FeatureFlag;
import org.example.goalinproject.system_governance.repository.SAFeatureFlagRepository; // Repo bạn đã có
import org.example.goalinproject.system_governance.service.SystemConfigService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SystemConfigServiceImpl implements SystemConfigService {

    private final SAFeatureFlagRepository featureFlagRepository;

    @Override
    public boolean isFeatureEnabled(String featureKey) {
        return featureFlagRepository.findByFeatureKey(featureKey)
                .map(FeatureFlag::getIsEnabled)
                .orElse(false);
    }
}