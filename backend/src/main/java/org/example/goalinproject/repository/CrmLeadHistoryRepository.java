package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmLeadHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrmLeadHistoryRepository extends JpaRepository<CrmLeadHistory, Long> {
    List<CrmLeadHistory> findByLeadIdOrderByCreatedAtDesc(Long leadId);
}
