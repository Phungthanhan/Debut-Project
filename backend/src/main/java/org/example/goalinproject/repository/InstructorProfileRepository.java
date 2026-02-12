package org.example.goalinproject.repository;

import org.example.goalinproject.entity.InstructorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
@Repository
public interface InstructorProfileRepository extends JpaRepository<InstructorProfile, Long> {
    Optional<InstructorProfile> findByUserId(Long userId);

<<<<<<< HEAD
    List<InstructorProfile> findByUserIdIn(Collection<Long> userIds);
=======
    Optional<InstructorProfile> findByUser_Email(String email);
>>>>>>> origin/feature/enrollment
}
