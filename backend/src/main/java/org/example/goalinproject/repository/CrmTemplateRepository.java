<<<<<<< HEAD:backend/src/main/java/org/example/goalinproject/crm/repository/CrmTemplateRepository.java
package org.example.goalinproject.crm.repository;

import org.example.goalinproject.crm.enums.TemplateType;
=======
package org.example.goalinproject.repository;
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284:backend/src/main/java/org/example/goalinproject/repository/CrmTemplateRepository.java
import org.example.goalinproject.entity.CrmTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

<<<<<<< HEAD:backend/src/main/java/org/example/goalinproject/crm/repository/CrmTemplateRepository.java
import java.util.List;
@Repository
public interface CrmTemplateRepository extends JpaRepository<CrmTemplate, Long>{
    List<CrmTemplate> findByType(TemplateType type);
=======
@Repository
public interface CrmTemplateRepository extends JpaRepository<CrmTemplate, Long> {
>>>>>>> 85948888546c943235a89129afc7dcde84e3c284:backend/src/main/java/org/example/goalinproject/repository/CrmTemplateRepository.java
}
