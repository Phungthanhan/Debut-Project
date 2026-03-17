package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CrmWorkflowRepository extends JpaRepository<CrmWorkflow, Long> {
}