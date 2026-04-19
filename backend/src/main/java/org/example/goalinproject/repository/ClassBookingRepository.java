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

    // (Giữ nguyên các hàm cơ bản không liên quan đến query heatmap)
    Optional<ClassBooking> findFirstByStudentIdAndStatusInOrderByUpdatedAtDesc(Long studentId, List<BookingStatus> statuses);
    Optional<ClassBooking> findByStudentIdAndMatchedClassIdAndStatus(Long studentId, Long matchedClassId, BookingStatus status);
    Optional<ClassBooking> findByStudentIdAndBlueprintIdAndStatus(Long studentId, Long blueprintId, BookingStatus status);

    // =========================================================================
    // 🔥 1. KICKOFF POOL (BỂ CHỜ BUỔI 1) - CHỈ LẤY SCHEDULE_DRIVEN
    // =========================================================================
    @Query("SELECT bs.dayOfWeek, bs.timeSlot, COUNT(DISTINCT cb.studentId) " +
            "FROM ClassBooking cb " +
            "JOIN BookingTimeSlot bs ON cb.id = bs.bookingId " +
            "JOIN SessionBlueprint sb ON cb.blueprintId = sb.id " +
            "WHERE (cb.status IN ('WAITING', 'PROPOSED_MATCH') " +
            "   OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL)) " +
            "AND sb.matchingRule = 'SCHEDULE_DRIVEN' " +
            "AND (:pathwayId IS NULL OR cb.pathwayId = :pathwayId) " + // 👉 BỔ SUNG DÒNG NÀY
            "GROUP BY bs.dayOfWeek, bs.timeSlot")
    List<Object[]> countWaitingStudentsForKickoff(@Param("pathwayId") Long pathwayId);

    // Lấy chi tiết học sinh cho ô Lịch (Kickoff)
    @Query("SELECT cb FROM ClassBooking cb " +
            "JOIN BookingTimeSlot bs ON cb.id = bs.bookingId " +
            "JOIN SessionBlueprint sb ON cb.blueprintId = sb.id " +
            "WHERE (cb.status IN ('WAITING', 'PROPOSED_MATCH') " +
            "   OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL)) " +
            "AND bs.dayOfWeek = :dayOfWeek " +
            "AND bs.timeSlot = :timeSlot " +
            "AND sb.matchingRule = 'SCHEDULE_DRIVEN' " +
            "AND (:pathwayId IS NULL OR cb.pathwayId = :pathwayId) " + // 👉 BỔ SUNG DÒNG NÀY
            "ORDER BY cb.createdAt ASC")
    List<ClassBooking> findKickoffBookingsBySchedule(
            @Param("dayOfWeek") org.example.goalinproject.coaching_group.enums.DayOfWeekEnum dayOfWeek,
            @Param("timeSlot") String timeSlot,
            @Param("pathwayId") Long pathwayId);


    // =========================================================================
    // 🔥 2. DEEP-DIVE POOL (BỂ CHUYÊN SÂU) - CHỈ LẤY TAG_DRIVEN
    // =========================================================================
    @Query(value = "SELECT " +
            "'FLEXIBLE' AS day_of_week, " +
            "'Tùy chọn' AS time_slot, " +
            "t.tag_key, " +
            "COUNT(DISTINCT cb.student_id), " +
            "sp.target_type, " +
            "pw.name, " +
            "cb.target_session_index " +
            "FROM class_bookings cb " +
            "JOIN session_blueprints sb ON cb.blueprint_id = sb.id " +
            "JOIN blueprint_matching_tags brt ON cb.blueprint_id = brt.blueprint_id " +
            "JOIN tags t ON brt.tag_id = t.id " +
            "JOIN student_profiles sp ON cb.student_id = sp.user_id " +
            "JOIN coaching_pathways pw ON cb.pathway_id = pw.id " +
            "WHERE (cb.status IN ('WAITING', 'PROPOSED_MATCH') " +
            "   OR (cb.status = 'CONFIRMED' AND cb.matched_class_id IS NULL)) " +
            "AND sb.matching_rule = 'TAG_DRIVEN' " + // 👉 Bắt buộc: Quy tắc ghép theo Tag
            "GROUP BY t.tag_key, sp.target_type, pw.name, cb.target_session_index " +
            "ORDER BY COUNT(DISTINCT cb.student_id) DESC",
            nativeQuery = true)
    List<Object[]> getDeepDiveHeatmapData();

    // Lấy chi tiết học sinh cho nhóm Tag (Deep-dive)
    @Query("SELECT cb FROM ClassBooking cb " +
            "JOIN SessionBlueprint sb ON cb.blueprintId = sb.id " +
            "JOIN BlueprintMatchingTag brt ON cb.blueprintId = brt.blueprintId " +
            "JOIN Tag t ON brt.tagId = t.id " +
            "WHERE t.tagKey = :tagKey " +
            "AND sb.matchingRule = 'TAG_DRIVEN' " +
            "AND (cb.status IN ('WAITING', 'PROPOSED_MATCH') " +
            "  OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL))")
    List<ClassBooking> findDeepDiveBookingsByTag(@Param("tagKey") String tagKey);


    // =========================================================================
    // 3. SEARCH VÀ CÁC HÀM KHÁC (Giữ nguyên)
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

    @Query("SELECT cb FROM ClassBooking cb WHERE cb.blueprintId = :blueprintId " +
            "AND (cb.status = 'WAITING' OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL)) " +
            "ORDER BY cb.createdAt ASC")
    Page<ClassBooking> findAvailableBookingsByBlueprintId(@Param("blueprintId") Long blueprintId, Pageable pageable);

    // Cần cho logic của AI Matcher (Job)
    @Query("SELECT cb FROM ClassBooking cb WHERE cb.status = 'WAITING' OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL)")
    List<ClassBooking> findStudentsForAiMatching();

    Optional<ClassBooking> findByStudentIdAndBlueprintId(Long studentId, Long blueprintId);

    // =========================================================================
    // CÁC HÀM BỔ SUNG ĐỂ TƯƠNG THÍCH VỚI TẠO LỚP NHÁP VÀ LOGIC CŨ
    // =========================================================================

    // Dùng cho hàm createDraftClassFromPool (Tìm booking của 1 học sinh)
    Optional<ClassBooking> findByStudentIdAndStatusInOrderByUpdatedAtDesc(
            Long studentId, List<BookingStatus> statuses);

    // Hàm đếm học sinh theo lịch chung (Phòng trường hợp các logic cũ vẫn đang gọi)
    @Query("SELECT bs.dayOfWeek, bs.timeSlot, COUNT(DISTINCT cb.studentId) " +
            "FROM ClassBooking cb " +
            "JOIN BookingTimeSlot bs ON cb.id = bs.bookingId " +
            "WHERE (cb.status IN ('WAITING', 'PROPOSED_MATCH') " +
            "   OR (cb.status = 'CONFIRMED' AND cb.matchedClassId IS NULL)) " +
            "GROUP BY bs.dayOfWeek, bs.timeSlot")
    List<Object[]> countWaitingStudentsBySchedule();

    // Thêm vào ClassBookingRepository.java
    @Query("SELECT cb FROM ClassBooking cb " +
            "JOIN ClassEntity c ON cb.matchedClassId = c.id " +
            "WHERE cb.status = :bookingStatus " +
            "AND c.status = :classStatus")
    List<ClassBooking> findCompletedClassBookings(
            @Param("bookingStatus") BookingStatus bookingStatus,
            @Param("classStatus") org.example.goalinproject.enrollment.enums.ClassStatus classStatus);


    // =========================================================================
    // CÁC HÀM DÙNG CHO TIẾN TRÌNH CHẠY NGẦM (BACKGROUND JOBS)
    // =========================================================================

    // 1. Dùng cho Job Fallback (Nới lỏng sĩ số): Tìm học sinh chờ quá lâu
    List<ClassBooking> findByStatusAndUpdatedAtBefore(BookingStatus status, LocalDateTime time);

    // 2. Dùng cho Job AI Matcher (Top-up): Đếm số học sinh đang ở trong 1 Lớp nháp
    List<ClassBooking> findByMatchedClassId(Long matchedClassId);

    // 3. Dùng cho Job Deadline Check: Tìm học sinh MATCHED quá 24h chưa thanh toán
    @Query("SELECT cb FROM ClassBooking cb " +
            "WHERE cb.status = :status " +
            "AND cb.updatedAt < :deadlineTime")
    List<ClassBooking> findExpiredMatches(
            @Param("deadlineTime") LocalDateTime deadlineTime,
            @Param("status") BookingStatus status);

    // =========================================================================
    // 1. DÀNH CHO JOB 7.3 (DEADLINE CHECKER - QUÉT PHẠT)
    // Tìm những đứa lớp đã học xong (COMPLETED), có bài khảo sát,
    // nhưng quá 48h rồi vẫn chưa chịu làm.
    // =========================================================================
    @Query("SELECT cb FROM ClassBooking cb " +
            "JOIN ClassEntity c ON cb.matchedClassId = c.id " +
            "JOIN SessionBlueprint sb ON cb.blueprintId = sb.id " +
            "WHERE cb.status = :bookingStatus " +
            "AND c.status = :classStatus " +
            "AND c.updatedAt < :deadlineTime " +
            "AND sb.surveyId IS NOT NULL " +
            "AND NOT EXISTS (" +
            "   SELECT 1 FROM CoachingSurveyResponse csr " +
            "   WHERE csr.surveyId = sb.surveyId AND csr.studentId = cb.studentId" +
            ")")
    List<ClassBooking> findExpiredSurveys(
            @Param("deadlineTime") LocalDateTime deadlineTime,
            @Param("bookingStatus") BookingStatus bookingStatus,
            @Param("classStatus") org.example.goalinproject.enrollment.enums.ClassStatus classStatus);

    // =========================================================================
    // 2. DÀNH CHO JOB 7.4 (CLASS SPLITTING ENGINE - RÃ LỚP CHUYÊN SÂU)
    // Tìm những đứa đủ điều kiện rã lớp: Lớp đã COMPLETED VÀ (Buổi đó không có Survey HOẶC Đã làm Survey xong).
    // =========================================================================
    @Query("SELECT cb FROM ClassBooking cb " +
            "JOIN ClassEntity c ON cb.matchedClassId = c.id " +
            "JOIN SessionBlueprint sb ON cb.blueprintId = sb.id " +
            "WHERE cb.status = 'CONFIRMED' " +
            "AND c.status = 'COMPLETED' " +
            "AND (sb.surveyId IS NULL OR EXISTS (" +
            "   SELECT 1 FROM CoachingSurveyResponse csr " +
            "   WHERE csr.surveyId = sb.surveyId AND csr.studentId = cb.studentId" +
            "))")
    List<ClassBooking> findReadyToSplitBookings();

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

    List<ClassBooking> findByMatchedClassIdAndStatus(Long classId, BookingStatus status);

    long countByMatchedClassIdAndStatusIn(Long matchedClassId, List<BookingStatus> statuses);

    Optional<ClassBooking> findByStudentIdAndMatchedClassId(Long studentId, Long matchedClassId);

    Page<ClassBooking> findByBlueprintIdAndStatusOrderByCreatedAtAsc(Long blueprintId, BookingStatus status, Pageable pageable);

    Optional<ClassBooking> findFirstByStudentIdAndPathwayIdAndStatusInOrderByUpdatedAtDesc(
            Long studentId, Long pathwayId, List<BookingStatus> statuses);

}