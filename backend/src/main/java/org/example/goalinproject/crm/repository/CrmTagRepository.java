package org.example.goalinproject.crm.repository;

import org.example.goalinproject.entity.CrmTag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CrmTagRepository extends JpaRepository<CrmTag, Long> {
    List<CrmTag> findByIsActiveTrue();
}
