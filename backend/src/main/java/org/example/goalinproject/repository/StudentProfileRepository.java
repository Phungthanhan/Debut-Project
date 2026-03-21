package org.example.goalinproject.repository;

import org.example.goalinproject.entity.StudentProfiles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfiles, Long> {
    Optional<StudentProfiles> findByUserId(Long userId);
    List<StudentProfiles> findByUserIdIn(List<Long> userIds);
}
