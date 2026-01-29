package org.example.goalinproject.repository;
import org.example.goalinproject.entity.ClassSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClassScheduleRepository extends JpaRepository<ClassSchedule, Long> {
    List<ClassSchedule> findByTeachingClassIdOrderByStartTimeAsc(Long classId);
}