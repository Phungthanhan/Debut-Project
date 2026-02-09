package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ClassScheduleIncident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassScheduleIncidentRepository extends JpaRepository<ClassScheduleIncident, Long> {
    List<ClassScheduleIncident> findByScheduleId(Long scheduleId);
    // ĐÚNG: Chỉ tìm theo ID buổi học, lấy hết tất cả lỗi Kỹ thuật, Giáo viên... ra
    List<ClassScheduleIncident> findByScheduleIdOrderByCreatedAtDesc(Long scheduleId);
}
