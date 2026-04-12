package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CoachingSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CoachingSlotRepository extends JpaRepository<CoachingSlot, Long> {

    @Query("SELECT s FROM CoachingSlot s " +
            "WHERE s.operatorId = :operatorId " + // Lưu ý: Entity CoachingSlot phải có field operatorId
            "AND s.operatorStatus = :status " +
            "AND s.startTime BETWEEN :startOfDay AND :endOfDay")
    List<CoachingSlot> findByOperatorAndDate(
            @Param("operatorId") Long operatorId,
            @Param("status") String status,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );

    List<CoachingSlot> findByOperatorIdAndOperatorStatusAndStartTimeBetween(
            Long operatorId,
            String operatorStatus,
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );

    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM CoachingSlot s " +
            "JOIN CoachingSession c ON s.sessionId = c.id " +
            "WHERE (c.instructorId = :userId OR s.operatorId = :userId OR c.studentId = :userId) " +
            "AND (:excludeSessionId IS NULL OR s.sessionId != :excludeSessionId) " +
            "AND s.startTime < :newEnd AND s.endTime > :newStart " +
            "AND c.status != 'CANCELED'") // Bỏ qua các lớp đã bị hủy
    boolean isUserBusyInCoaching(
            @Param("userId") Long userId,
            @Param("newStart") LocalDateTime newStart,
            @Param("newEnd") LocalDateTime newEnd,
            @Param("excludeSessionId") Long excludeSessionId
    );

    List<CoachingSlot> findBySessionId(Long sessionId);

    List<CoachingSlot> findByStatusAndEndTimeBefore(String status, LocalDateTime endTime);

    @Query("SELECT s FROM CoachingSlot s " +
            "WHERE s.sessionId IN (" +
            "SELECT cs.id FROM CoachingSession cs WHERE cs.instructorId = :instructorId" +
            ") " +
            "AND s.startTime BETWEEN :fromTime AND :toTime " +
            "AND s.status != 'CANCELLED'")
    List<CoachingSlot> findByInstructorAndDateRange(
            @Param("instructorId") Long instructorId,
            @Param("fromTime") LocalDateTime fromTime,
            @Param("toTime") LocalDateTime toTime
    );

    void deleteBySessionId(Long sessionId);

    // Tìm các buổi Coaching đã kết thúc trong khoảng thời gian và chưa có link Record
    List<CoachingSlot> findByEndTimeBetweenAndRecordingUrlIsNull(LocalDateTime startTime, LocalDateTime endTime);

    // Tìm các Slot của 1 Session đã có link Record (Để lấy danh sách link cũ)
    List<CoachingSlot> findBySessionIdAndRecordingUrlIsNotNull(Long sessionId);

    List<CoachingSlot> findBySessionIdOrderByStartTimeAsc(Long sessionId);

    // Kiểm tra Giảng viên có bận không (Phải JOIN qua CoachingSession để lấy InstructorId)
    @Query("SELECT COUNT(s) > 0 FROM CoachingSlot s JOIN CoachingSession cs ON s.sessionId = cs.id " +
            "WHERE cs.instructorId = :instructorId AND s.sessionId != :ignoreSessionId " +
            "AND s.startTime < :endTime AND s.endTime > :startTime AND cs.status != 'CANCELED'")
    boolean isInstructorBusy(Long instructorId, LocalDateTime startTime, LocalDateTime endTime, Long ignoreSessionId);

    // Kiểm tra Trợ giảng có bận không (Tìm trực tiếp trên Slot vì có lưu operatorId)
    @Query("SELECT COUNT(s) > 0 FROM CoachingSlot s JOIN CoachingSession cs ON s.sessionId = cs.id " +
            "WHERE s.operatorId = :operatorId AND s.sessionId != :ignoreSessionId " +
            "AND s.startTime < :endTime AND s.endTime > :startTime AND cs.status != 'CANCELED'")
    boolean isOperatorBusy(Long operatorId, LocalDateTime startTime, LocalDateTime endTime, Long ignoreSessionId);
}
