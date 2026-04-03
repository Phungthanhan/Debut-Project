package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmSegment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CrmSegmentRepository extends JpaRepository<CrmSegment, Long> {
}