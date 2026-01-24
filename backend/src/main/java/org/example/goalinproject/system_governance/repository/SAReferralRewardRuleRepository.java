package org.example.goalinproject.system_governance.repository;

import org.example.goalinproject.entity.ReferralRewardRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SAReferralRewardRuleRepository extends JpaRepository<ReferralRewardRule, Long> {
    List<ReferralRewardRule> findByCampaignId(Long campaignId);
}
