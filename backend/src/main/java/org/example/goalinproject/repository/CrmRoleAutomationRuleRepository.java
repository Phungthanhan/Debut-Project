package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmRoleAutomationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CrmRoleAutomationRuleRepository extends JpaRepository<CrmRoleAutomationRule, Long> {
    List<CrmRoleAutomationRule> findByIsActiveTrue();
}