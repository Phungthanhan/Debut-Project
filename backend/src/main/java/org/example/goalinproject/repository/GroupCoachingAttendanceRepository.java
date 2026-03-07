package org.example.goalinproject.repository;
import org.example.goalinproject.entity.GroupCoachingAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupCoachingAttendanceRepository extends JpaRepository<GroupCoachingAttendance, Long> {
    Optional<GroupCoachingAttendance> findBySessionIdAndStudentId(Long sessionId, Long studentId);
    List<GroupCoachingAttendance> findBySessionId(Long sessionId);

    // Đếm số buổi có mặt (PRESENT) của 1 học viên trong 1 lớp (thông qua danh sách sessions của lớp đó)
    @Query("SELECT COUNT(a) FROM GroupCoachingAttendance a " +
            "JOIN GroupCoachingSession s ON a.sessionId = s.id " +
            "WHERE s.classId = :classId AND a.studentId = :studentId AND a.status = 'PRESENT'")
    long countPresentSessions(@Param("classId") Long classId, @Param("studentId") Long studentId);
}
