package org.example.goalinproject.repository;
import org.example.goalinproject.entity.CrmTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CrmTemplateRepository extends JpaRepository<CrmTemplate, Long> {
}
