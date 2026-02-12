package org.example.goalinproject.repository;

<<<<<<< HEAD
import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.ClassParticipation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassParticipationRepository extends JpaRepository<ClassParticipation, Long> {

    // Hàm đếm số học viên trong một lớp cụ thể với trạng thái nhất định
    // Ví dụ: Đếm số người đang học (STUDYING) trong lớp 1001
    long countByClassIdAndStatus(Long classId, ParticipationStatus status);

    // Hoặc đếm tất cả không quan tâm status
    long countByClassId(Long classId);

    List<ClassParticipation> findByClassIdAndStatus(Long classId, ParticipationStatus status);

    List<ClassParticipation> findByClassIdAndStatusIn(Long classId, List<ParticipationStatus> statuses);

    long countByClassIdAndStatusIn(Long classId, List<ParticipationStatus> statuses);


}
=======
import org.example.goalinproject.entity.ClassParticipation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ClassParticipationRepository extends JpaRepository<ClassParticipation, Long> {
}
>>>>>>> origin/feature/enrollment
