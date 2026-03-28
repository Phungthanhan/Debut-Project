package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AffiliateCourseRepository extends JpaRepository<AffiliateCourse, Long> {
    boolean existsByTitleIgnoreCase(String title);
}
