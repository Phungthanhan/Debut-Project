package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CommissionPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CommissionPolicyRepository extends JpaRepository<CommissionPolicy, Long> {
    Optional<CommissionPolicy> findFirstByIsActiveTrue();
}
