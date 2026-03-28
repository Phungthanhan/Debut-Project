package org.example.goalinproject.repository;

import org.example.goalinproject.entity.KpiDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KpiDefinitionRepository extends JpaRepository<KpiDefinition, Long> {
}
