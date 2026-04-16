package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateBadge;
import org.example.goalinproject.lms.enums.BadgeTrigger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AffiliateBadgeRepository extends JpaRepository<AffiliateBadge, Integer> {
    List<AffiliateBadge> findByTriggerType(BadgeTrigger triggerType);
}