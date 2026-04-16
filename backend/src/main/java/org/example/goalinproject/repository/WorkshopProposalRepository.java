package org.example.goalinproject.repository;

import org.example.goalinproject.entity.WorkshopProposal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkshopProposalRepository extends JpaRepository<WorkshopProposal, Long> {
    List<WorkshopProposal> findByInstructorId(Long userId);
    List<WorkshopProposal> findTop5ByInstructorIdOrderByCreatedAtDesc(Long instructorId);
}
