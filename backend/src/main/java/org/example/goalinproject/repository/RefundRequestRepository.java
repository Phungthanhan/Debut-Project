package org.example.goalinproject.repository;

import org.example.goalinproject.entity.RefundRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RefundRequestRepository extends JpaRepository<RefundRequest, Long> {
    List<RefundRequest> findByRequesterUserIdOrderByCreatedAtDesc(Long userId);
}
