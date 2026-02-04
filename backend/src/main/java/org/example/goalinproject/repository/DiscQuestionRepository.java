package org.example.goalinproject.repository;

import org.example.goalinproject.disc.enums.DiscQuestionStatus;
import org.example.goalinproject.entity.DiscQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiscQuestionRepository extends JpaRepository<DiscQuestion, Long> {
    List<DiscQuestion> findAllByDiscTestIdOrderByIdAsc(Long discTestId);
    int countByDiscTestIdAndStatus(Long discTestId, DiscQuestionStatus discQuestionStatus);

    @Query("SELECT DISTINCT q FROM DiscQuestion q " +
            "LEFT JOIN FETCH q.options " +
            "WHERE q.discTest.id = :testId " +
            "AND q.status = 'active' " +
            "ORDER BY q.orderIndex ASC")
    List<DiscQuestion> findAllByTestIdAndActive(@Param("testId") Long testId);
}
