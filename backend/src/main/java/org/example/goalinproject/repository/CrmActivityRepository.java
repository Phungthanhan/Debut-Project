package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrmActivityRepository extends JpaRepository<CrmActivity, Long> {
    List<CrmActivity> findByLeadIdOrderByCreatedAtDesc(Long leadId);

    boolean existsByLeadIdAndActivityTypeAndContentContaining(Long leadId, String activityType, String contentSearch);
}