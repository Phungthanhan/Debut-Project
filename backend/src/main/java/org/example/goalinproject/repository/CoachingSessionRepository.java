package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CoachingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoachingSessionRepository extends JpaRepository<CoachingSession, Long> {
    // Hiện tại OperatingServiceImpl chỉ cần dùng hàm findById() có sẵn.
    // Nếu sau này bạn cần tìm Session theo Student hay Instructor thì thêm hàm:
    // List<CoachingSession> findByStudentId(Long studentId);
    List<CoachingSession> findByOperatorIdAndOperatorStatus(Long operatorId, String operatorStatus);
}
