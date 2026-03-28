package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmLeadSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrmLeadSourceRepository extends JpaRepository<CrmLeadSource, Long> {
    List<CrmLeadSource> findByIsActiveTrueOrderByNameAsc();
    Optional<CrmLeadSource> findByCode(String code);
}
