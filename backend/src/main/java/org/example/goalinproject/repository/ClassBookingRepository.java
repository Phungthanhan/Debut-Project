package org.example.goalinproject.repository;

import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.entity.ClassBooking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClassBookingRepository extends JpaRepository<ClassBooking, Long> {
    // Tìm booking đang active (WAITING, MATCHED, CONFIRMED) mới nhất của học viên
    Optional<ClassBooking> findFirstByStudentIdAndStatusInOrderByUpdatedAtDesc(
            Long studentId, List<BookingStatus> statuses);

    // Thêm vào ClassBookingRepository:
    Optional<ClassBooking> findByStudentIdAndMatchedClassIdAndStatus(
            Long studentId, Long matchedClassId, BookingStatus status);

    Optional<ClassBooking> findByStudentIdAndBlueprintIdAndStatus(Long studentId, Long blueprintId, BookingStatus status);

    // Lấy danh sách ID các bài Khảo sát mà Học sinh chưa làm sau khi đã tham gia lớp (CONFIRMED)
    // Lấy danh sách ID các bài Khảo sát mà Học sinh chưa làm sau khi đã tham gia lớp (CONFIRMED)
    @Query("SELECT sb.surveyId FROM ClassBooking cb " +
            "JOIN SessionBlueprint sb ON cb.blueprintId = sb.id " +
            "WHERE cb.studentId = :studentId " +
            "AND cb.status = org.example.goalinproject.coaching_group.enums.BookingStatus.CONFIRMED " +
            "AND sb.surveyId IS NOT NULL " +
            "AND NOT EXISTS (" +
            "SELECT 1 FROM CoachingSurveyResponse csr WHERE csr.surveyId = sb.surveyId AND csr.studentId = :studentId" +
            ") " +
            "ORDER BY cb.updatedAt DESC")
    List<Long> findPendingSurveyIds(@Param("studentId") Long studentId);

    // API 4.5: Lấy Biểu đồ nhiệt Bể chờ (Gom nhóm theo Khung giờ và Thẻ điều kiện)
    // API 4.5: Lấy Biểu đồ nhiệt Bể chờ
    @Query("SELECT bts.dayOfWeek, bts.timeSlot, t.tagKey, COUNT(DISTINCT cb.studentId) " +
            "FROM ClassBooking cb, BookingTimeSlot bts, BlueprintRequiredTag brt, Tag t " +
            "WHERE cb.id = bts.bookingId " +
            "AND cb.blueprintId = brt.blueprintId " +
            "AND brt.tagId = t.id " +
            "AND cb.status = 'WAITING' " + // 🔥 Rút gọn lại thành chuỗi cho an toàn
            "GROUP BY bts.dayOfWeek, bts.timeSlot, t.tagKey " +
            "ORDER BY COUNT(DISTINCT cb.studentId) DESC")
    List<Object[]> getPoolHeatmapData();

    // 1. Dùng cho Job Match Classes: Tìm tất cả học sinh đang ở Bể chờ của một Blueprint
    List<ClassBooking> findByBlueprintIdAndStatusOrderByCreatedAtAsc(Long blueprintId, BookingStatus status);

    // 2. Dùng cho Job Deadline Check: Lấy các booking MATCHED quá 24h chưa thanh toán nốt
    @Query("SELECT cb FROM ClassBooking cb " +
            "WHERE cb.status = org.example.goalinproject.coaching_group.enums.BookingStatus.MATCHED " +
            "AND cb.updatedAt < :deadlineTime")
    List<ClassBooking> findExpiredMatches(@Param("deadlineTime") LocalDateTime deadlineTime);

    List<ClassBooking> findByStatus(BookingStatus status);

    List<ClassBooking> findByMatchedClassIdAndStatus(Long classId, BookingStatus status);

    List<ClassBooking> findByMatchedClassId(Long matchedClassId);

    @Query(value = "SELECT sb.survey_id FROM session_blueprints sb " +
            "WHERE sb.survey_id IS NOT NULL " +
            // Điều kiện 1: Học sinh CHƯA nộp bài khảo sát này
            "AND sb.survey_id NOT IN (SELECT survey_id FROM coaching_survey_responses WHERE student_id = :studentId) " +
            "AND ( " +
            // Điều kiện 2: Học sinh đang nằm trong Bể chờ của Blueprint này
            "   sb.id IN (SELECT blueprint_id FROM class_bookings WHERE student_id = :studentId) " +
            "   OR " +
            // Điều kiện 3: Hoặc Học sinh đang học Lớp chính thức thuộc Blueprint này
            "   sb.id IN (SELECT c.blueprint_id FROM class_participations cp JOIN classes c ON cp.class_id = c.id WHERE cp.student_id = :studentId) " +
            ") LIMIT 1", nativeQuery = true)
    Long findFirstPendingSurveyId(@Param("studentId") Long studentId);

    Page<ClassBooking> findByBlueprintIdAndStatusOrderByCreatedAtAsc(Long blueprintId, BookingStatus status, Pageable pageable);

    Optional<ClassBooking> findByStudentIdAndMatchedClassId(Long studentId, Long matchedClassId);

    // 🔥 LỰA CHỌN 2: BỐC HỌC SINH TỪ BỂ CHỜ DỰA THEO THẺ CỦA BLUEPRINT (Đồng bộ 100% với Heatmap)
    @Query("SELECT cb FROM ClassBooking cb, BookingTimeSlot bs, BlueprintRequiredTag brt, Tag t " +
            "WHERE cb.id = bs.bookingId " +
            "AND cb.blueprintId = brt.blueprintId " +
            "AND brt.tagId = t.id " +
            "AND cb.status = 'WAITING' " +
            "AND t.tagKey = :tagKey " +
            "AND bs.timeSlot = :timeSlot")
    List<ClassBooking> findWaitingBookingsByTagAndTime(
            @Param("tagKey") String tagKey,
            @Param("timeSlot") String timeSlot);
}
