package org.example.goalinproject.repository;
import org.example.goalinproject.entity.SlotLock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public interface SlotLockRepository extends JpaRepository<SlotLock, Long> {
    // Đếm số lượng lock của một lớp (để check full chỗ)
    long countByTeachingClassIdAndExpiredAtAfter(Long classId, LocalDateTime now);
    void deleteByStudentIdAndTeachingClassId(Long studentId, Long classId);
    void deleteByExpiredAtBefore(LocalDateTime now);
}