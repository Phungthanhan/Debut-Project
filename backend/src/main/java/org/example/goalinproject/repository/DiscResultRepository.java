package org.example.goalinproject.repository;

import org.example.goalinproject.entity.DiscResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DiscResultRepository extends JpaRepository<DiscResult,Long> {
    @Query("SELECT r.dominantType FROM DiscResult r " +
            "WHERE r.attempt.discTest.id = :templateId " +
            "GROUP BY r.dominantType " +
            "ORDER BY COUNT(r) DESC LIMIT 1")
    String findMostPopularTypeByTemplateId(@Param("templateId") Long templateId);
}
