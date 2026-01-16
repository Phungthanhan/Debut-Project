package org.example.goalinproject.repository;

import org.example.goalinproject.entity.DiscTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DiscTestRepository extends JpaRepository<DiscTest, Long> {
    boolean existsByCode(String code);
}
