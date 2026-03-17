package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CrmActivityRepository extends JpaRepository<CrmActivity, Long> {
    boolean existsByLeadIdAndActivityTypeAndContentContaining(Long leadId, String activityType, String contentSearch);
}