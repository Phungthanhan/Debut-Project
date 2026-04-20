package org.example.goalinproject.repository;

import org.example.goalinproject.entity.StudentJourney;
import org.example.goalinproject.coaching_group.enums.JourneyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentJourneyRepository extends JpaRepository<StudentJourney, Long> {
    List<StudentJourney> findAllByStudentId(Long studentId);
    // Tìm hành trình đang học của 1 user
    Optional<StudentJourney> findByStudentIdAndStatus(Long studentId, JourneyStatus status);

    // Dùng để lấy hàng loạt hành trình của các học viên trong Bể chờ
    List<StudentJourney> findByStudentIdInAndStatus(List<Long> studentIds, JourneyStatus status);

    Optional<StudentJourney> findByStudentIdAndPathwayId(Long studentId, Long pathwayId);
}
