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

    Optional<ClassBooking> findFirstByStudentIdAndStatusInOrderByUpdatedAtDesc(
            Long studentId, List<BookingStatus> statuses);

    Optional<ClassBooking> findByStudentIdAndMatchedClassIdAndStatus(
            Long studentId, Long matchedClassId, BookingStatus status);

    Optional<ClassBooking> findByStudentIdAndBlueprintIdAndStatus(Long studentId, Long blueprintId, BookingStatus status);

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

    @Query(value = "SELECT " +
            "'FLEXIBLE' AS day_of_week, " +
            "'Tùy chọn' AS time_slot, " +
            "t.tag_key, " +
            "COUNT(DISTINCT cb.student_id), " +
            "sp.target_type, " +
            "pw.name, " +
            "cb.target_session_index " +
            "FROM class_bookings cb " +
            "JOIN blueprint_matching_tags brt ON cb.blueprint_id = brt.blueprint_id " +
            "JOIN tags t ON brt.tag_id = t.id " +
            "JOIN student_profiles sp ON cb.student_id = sp.user_id " +
            "JOIN coaching_pathways pw ON cb.pathway_id = pw.id " +
            "WHERE (cb.status IN ('WAITING', 'PROPOSED_MATCH') " +
            "   OR (cb.status = 'CONFIRMED' AND cb.matched_class_id IS NULL)) " +
            "GROUP BY t.tag_key, sp.target_type, pw.name, cb.target_session_index " +
            "ORDER BY COUNT(DISTINCT cb.student_id) DESC",
            nativeQuery = true)
    List<Object[]> getPoolHeatmapData();
    @Query("SELECT cb FROM ClassBooking cb " +
            "JOIN BlueprintMatchingTag brt ON cb.blueprintId = brt.blueprintId " +
            "JOIN Tag t ON brt.tagId = t.id " +
            "WHERE t.tagKey = :tagKey " +
            "AND (cb.status IN ('WAITING', 'PROPOSED_MATCH') " +
            "  OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL))")
    List<ClassBooking> findWaitingBookingsByTag(@Param("tagKey") String tagKey);
    List<ClassBooking> findByBlueprintIdAndStatusOrderByCreatedAtAsc(Long blueprintId, BookingStatus status);

    @Query("SELECT cb FROM ClassBooking cb " +
            "WHERE cb.status = org.example.goalinproject.coaching_group.enums.BookingStatus.MATCHED " +
            "AND cb.updatedAt < :deadlineTime")
    List<ClassBooking> findExpiredMatches(@Param("deadlineTime") LocalDateTime deadlineTime);

    List<ClassBooking> findByStatus(BookingStatus status);

    List<ClassBooking> findByMatchedClassIdAndStatus(Long classId, BookingStatus status);

    List<ClassBooking> findByMatchedClassId(Long matchedClassId);

    // 🔥 FIX: CHỈ BÁO NỢ KHẢO SÁT KHI LỚP ĐÃ CHỐT SỔ (COMPLETED)
    @Query("SELECT bp.surveyId FROM ClassBooking cb " +
            "JOIN ClassEntity c ON cb.matchedClassId = c.id " +
            "JOIN SessionBlueprint bp ON cb.blueprintId = bp.id " +
            "WHERE cb.studentId = :userId " +
            "AND cb.status = 'CONFIRMED' " + // Vé đã được duyệt vào học
            "AND c.status = 'COMPLETED' " +  // Lớp đã kết thúc
            "AND bp.surveyId IS NOT NULL " + // Blueprint có bài khảo sát
            "AND NOT EXISTS (" +
            "    SELECT 1 FROM CoachingSurveyResponse csr " +
            "    WHERE csr.surveyId = bp.surveyId " +
            "    AND csr.studentId = :userId" +
            ")")
    Long findFirstPendingSurveyId(@Param("userId") Long userId);

    Page<ClassBooking> findByBlueprintIdAndStatusOrderByCreatedAtAsc(Long blueprintId, BookingStatus status, Pageable pageable);

    // 🔥 API MỚI DÀNH RIÊNG CHO CHỨC NĂNG "VỚT HỌC VIÊN TỪ BỂ CHỜ" (Cho phép vớt cả ông có Bùa)
    @Query("SELECT cb FROM ClassBooking cb WHERE cb.blueprintId = :blueprintId " +
            "AND (cb.status = 'WAITING' OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL)) " +
            "ORDER BY cb.createdAt ASC")
    Page<ClassBooking> findAvailableBookingsByBlueprintId(@Param("blueprintId") Long blueprintId, Pageable pageable);

    Optional<ClassBooking> findByStudentIdAndMatchedClassId(Long studentId, Long matchedClassId);

    List<ClassBooking> findByStatusAndUpdatedAtBefore(BookingStatus status, LocalDateTime time);

    @Query("SELECT cb FROM ClassBooking cb " +
            "WHERE cb.status = :status " +
            "AND cb.updatedAt < :deadlineTime")
    List<ClassBooking> findExpiredMatches(
            @Param("deadlineTime") LocalDateTime deadlineTime,
            @Param("status") BookingStatus status);

    @Query("SELECT cb FROM ClassBooking cb " +
            "JOIN ClassEntity c ON cb.matchedClassId = c.id " +
            "JOIN SessionBlueprint sb ON cb.blueprintId = sb.id " +
            "WHERE cb.status = :bookingStatus " +
            "AND c.status = :classStatus " +
            "AND c.updatedAt < :deadlineTime " +
            "AND sb.surveyId IS NOT NULL " +
            "AND NOT EXISTS (" +
            "   SELECT 1 FROM SurveyResponse sr " +
            "   WHERE sr.surveyId = sb.surveyId AND sr.studentId = cb.studentId" +
            ")")
    List<ClassBooking> findExpiredSurveys(
            @Param("deadlineTime") LocalDateTime deadlineTime,
            @Param("bookingStatus") BookingStatus bookingStatus,
            @Param("classStatus") org.example.goalinproject.enrollment.enums.ClassStatus classStatus);

    // =========================================================================
    // TÌM CHI TIẾT Ô HEATMAP ĐỂ GẮP LỚP (BAO GỒM CẢ NGƯỜI CÓ BÙA)
    // =========================================================================
    @Query("SELECT cb FROM ClassBooking cb " +
            "JOIN BookingTimeSlot bs ON cb.id = bs.bookingId " +
            "JOIN BlueprintMatchingTag brt ON cb.blueprintId = brt.blueprintId " +
            "JOIN Tag t ON brt.tagId = t.id " +
            "WHERE (cb.status IN ('WAITING', 'PROPOSED_MATCH') " +
            "   OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL)) " +
            "AND t.tagKey = :tagKey " +
            "AND bs.dayOfWeek = :dayOfWeek " +
            "AND bs.timeSlot = :timeSlot")
    List<ClassBooking> findWaitingBookingsByTagAndTime(
            @Param("tagKey") String tagKey,
            @Param("dayOfWeek") org.example.goalinproject.coaching_group.enums.DayOfWeekEnum dayOfWeek,
            @Param("timeSlot") String timeSlot);

    Optional<ClassBooking> findByStudentIdAndStatusInOrderByUpdatedAtDesc(Long studentId, List<BookingStatus> bookingStatuses);

    // =========================================================================
    // SEARCH THỦ CÔNG (TÌM TẤT CẢ TỤI BƠ VƠ KỂ CẢ CÓ BÙA)
    // =========================================================================
    @Query("SELECT cb FROM ClassBooking cb " +
            "JOIN StudentProfiles sp ON cb.studentId = sp.user.id " +
            "JOIN User u ON sp.user.id = u.id " +
            "WHERE (cb.status IN ('WAITING', 'PROPOSED_MATCH', 'MATCHED') " +
            "   OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL)) " +
            "AND (:#{#targetType == null} = true OR sp.targetType = :targetType) " +
            "AND (LOWER(sp.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<ClassBooking> searchStudentsForPool(
            @Param("keyword") String keyword,
            @Param("targetType") String targetType);

    // =========================================================================
    // 🔥 HÀM MỚI DÀNH CHO AI MATCHING: TÌM TẤT CẢ HỌC SINH ĐỂ GOM
    // =========================================================================
    @Query("SELECT cb FROM ClassBooking cb WHERE cb.status = 'WAITING' OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL)")
    List<ClassBooking> findStudentsForAiMatching();

    Optional<ClassBooking> findByStudentIdAndBlueprintId(Long studentId, Long blueprintId);

    long countByMatchedClassIdAndStatusIn(Long matchedClassId, List<BookingStatus> statuses);

    Optional<ClassBooking> findFirstByStudentIdAndPathwayIdAndStatusInOrderByUpdatedAtDesc(
            Long studentId, Long pathwayId, List<BookingStatus> statuses);
    @Query("SELECT cb FROM ClassBooking cb " +
            "JOIN BookingTimeSlot bs ON cb.id = bs.bookingId " +
            "WHERE (cb.status IN ('WAITING', 'PROPOSED_MATCH') " +
            "   OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL)) " +
            "AND bs.dayOfWeek = :dayOfWeek " +
            "AND bs.timeSlot = :timeSlot " +
            "ORDER BY cb.createdAt ASC")
    List<ClassBooking> findWaitingBookingsBySchedule(
            @Param("dayOfWeek") org.example.goalinproject.coaching_group.enums.DayOfWeekEnum dayOfWeek,
            @Param("timeSlot") String timeSlot);
    @Query("SELECT bs.dayOfWeek, bs.timeSlot, COUNT(DISTINCT cb.studentId) " +
            "FROM ClassBooking cb " +
            "JOIN BookingTimeSlot bs ON cb.id = bs.bookingId " +
            "WHERE (cb.status IN ('WAITING', 'PROPOSED_MATCH') " +
            "   OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL)) " +
            "GROUP BY bs.dayOfWeek, bs.timeSlot")
    List<Object[]> countWaitingStudentsBySchedule();
}