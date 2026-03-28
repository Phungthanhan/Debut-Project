package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateQuiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AffiliateQuizRepository extends JpaRepository<AffiliateQuiz, Long> {
    Optional<AffiliateQuiz> findByCourseId(Long courseId);
}
