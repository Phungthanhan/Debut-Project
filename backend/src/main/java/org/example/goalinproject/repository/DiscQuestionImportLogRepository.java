package org.example.goalinproject.repository;

import org.example.goalinproject.entity.DiscQuestionImportLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiscQuestionImportLogRepository extends JpaRepository<DiscQuestionImportLog, Long> {
    List<DiscQuestionImportLog> findByDiscTestId(Long testId);
}
