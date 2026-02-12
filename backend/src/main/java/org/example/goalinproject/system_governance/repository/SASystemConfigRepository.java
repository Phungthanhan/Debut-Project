package org.example.goalinproject.system_governance.repository;

import org.example.goalinproject.entity.SystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SASystemConfigRepository extends JpaRepository<SystemConfig, Long> {
    Optional<SystemConfig> findByKey(String key);
    List<SystemConfig> findByGroupName(String groupName); // [cite: 391]
}