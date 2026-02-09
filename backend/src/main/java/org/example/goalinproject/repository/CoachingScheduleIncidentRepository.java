package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CoachingScheduleIncident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoachingScheduleIncidentRepository extends JpaRepository<CoachingScheduleIncident, Long> {

    // Tìm danh sách sự cố theo Slot ID, mới nhất lên đầu
    List<CoachingScheduleIncident> findBySlotIdOrderByCreatedAtDesc(Long slotId);

}
