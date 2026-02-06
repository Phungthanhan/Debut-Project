package org.example.goalinproject.repository;

import org.example.goalinproject.entity.StudentScheduleAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentScheduleAttendanceRepository extends JpaRepository<StudentScheduleAttendance, Long> {

    // Tìm kiếm dựa trên ID (Do entity giờ chỉ lưu ID)
    Optional<StudentScheduleAttendance> findByStudentIdAndScheduleId(Long studentId, Long scheduleId);
}