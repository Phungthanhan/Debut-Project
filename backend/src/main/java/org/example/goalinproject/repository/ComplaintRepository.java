package org.example.goalinproject.repository;

import org.example.goalinproject.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    Optional<Complaint> findById(Long id);

    Complaint save(Complaint complaint);
}
