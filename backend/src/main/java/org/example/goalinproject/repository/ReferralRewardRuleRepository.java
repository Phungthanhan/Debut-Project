package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ReferralRewardRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReferralRewardRuleRepository extends JpaRepository<ReferralRewardRule, Long> {
    List<ReferralRewardRule> findByCampaignId(Long campaignId);
}