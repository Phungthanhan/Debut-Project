package org.example.goalinproject.repository;

import org.example.goalinproject.entity.StudentScheduleAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

<<<<<<< HEAD
import java.util.List;
=======
>>>>>>> origin/feature/enrollment
import java.util.Optional;

@Repository
public interface StudentScheduleAttendanceRepository extends JpaRepository<StudentScheduleAttendance, Long> {

<<<<<<< HEAD
    // Lấy danh sách điểm danh của một buổi học
    List<StudentScheduleAttendance> findByScheduleId(Long scheduleId);

    // Tìm record của 1 học sinh cụ thể trong buổi học (để update)
    Optional<StudentScheduleAttendance> findByScheduleIdAndStudentId(Long scheduleId, Long studentId);
}
=======
    // Tìm kiếm dựa trên ID (Do entity giờ chỉ lưu ID)
    Optional<StudentScheduleAttendance> findByStudentIdAndScheduleId(Long studentId, Long scheduleId);
}
>>>>>>> origin/feature/enrollment
