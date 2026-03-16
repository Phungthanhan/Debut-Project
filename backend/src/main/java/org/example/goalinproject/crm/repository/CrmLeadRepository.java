// src/main/java/org/example/goalinproject/crm/repository/CrmLeadRepository.java
package org.example.goalinproject.crm.repository;

import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.crm.enums.LeadStage; // 🔥 IMPORT ENUM
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CrmLeadRepository extends JpaRepository<CrmLead, Long> {

    // Thay đổi String -> LeadStage
    long countByCurrentStage(LeadStage currentStage);
    long countByCurrentStageAndAssignedTo(LeadStage currentStage, Long assignedTo);

    Page<CrmLead> findByCurrentStageOrderBySlaDeadlineAsc(LeadStage currentStage, Pageable pageable);
    Page<CrmLead> findByCurrentStageAndAssignedToOrderBySlaDeadlineAsc(LeadStage currentStage, Long assignedTo, Pageable pageable);
}