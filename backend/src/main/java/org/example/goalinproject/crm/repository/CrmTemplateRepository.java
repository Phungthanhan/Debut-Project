package org.example.goalinproject.crm.repository;

import org.example.goalinproject.crm.enums.TemplateType;
import org.example.goalinproject.entity.CrmTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface CrmTemplateRepository extends JpaRepository<CrmTemplate, Long>{
    List<CrmTemplate> findByType(TemplateType type);
}
