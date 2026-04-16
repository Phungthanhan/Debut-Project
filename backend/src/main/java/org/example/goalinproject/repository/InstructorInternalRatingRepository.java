package org.example.goalinproject.repository;

import org.example.goalinproject.entity.InstructorInternalRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface InstructorInternalRatingRepository extends JpaRepository<InstructorInternalRating, Long> {
    @Query("SELECT COALESCE(SUM(r.scoreChange), 0) FROM InstructorInternalRating r WHERE r.instructorId = :instructorId")
    Integer getTotalScore(@Param("instructorId") Long instructorId);
}