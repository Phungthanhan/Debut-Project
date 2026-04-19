package org.example.goalinproject.repository;

import org.example.goalinproject.disc.enums.ReportStatus;
import org.example.goalinproject.disc.test.dto.projection.DiscReportProjection;
import org.example.goalinproject.entity.DiscDetailedReport;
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
public interface DiscDetailedReportRepository extends JpaRepository<DiscDetailedReport, Long> {

    Optional<DiscDetailedReport> findByDiscTestAttemptId(Long attemptId);

    List<DiscDetailedReport> findByStatus(ReportStatus status);

    /**
     * QUERY CẢI TIẾN: Hỗ trợ Lọc Trạng thái, Tìm kiếm Keyword, Lọc Ngày tháng và Logic Khóa (Lock)
     */
    @Query(value = """
        SELECT 
            r.id AS reportId,
            a.id AS attemptId,
            sp.full_name AS userName,
            u.email AS email,
            CAST(a.basic_result ->> 'dominantType' AS VARCHAR) AS dominantType,
            t.target_type AS targetType,
            r.status AS status,
            r.created_at AS createdAt,
            r.locked_by AS lockedBy,
            r.locked_at AS lockedAt
        FROM disc_detailed_reports r
        JOIN disc_test_attempts a ON r.disc_test_attempt_id = a.id
        JOIN users u ON a.user_id = u.id
        JOIN student_profiles sp ON sp.user_id = u.id
        JOIN disc_tests t ON a.disc_test_id = t.id
        
        WHERE 
            -- 1. Lọc theo trạng thái
            (CAST(:status AS text) IS NULL OR r.status = CAST(:status AS text))
            
            -- 2. Logic Available (Để các Admin không tranh nhau)
            AND (
                r.locked_by IS NULL
                OR r.locked_by = :currentUserId
                OR r.locked_at < CAST(:expiryTime AS timestamp)
            )
            
            -- 3. [MỚI] Tìm kiếm theo Tên hoặc Email (Không phân biệt hoa thường)
            AND (
                CAST(:keyword AS text) IS NULL 
                OR LOWER(sp.full_name) LIKE LOWER(CAST(:keyword AS text)) 
                OR LOWER(u.email) LIKE LOWER(CAST(:keyword AS text))
            )
            
            -- 4. [MỚI] Lọc theo khoảng ngày nộp
            AND (CAST(:fromDate AS timestamp) IS NULL OR r.created_at >= CAST(:fromDate AS timestamp))
            AND (CAST(:toDate AS timestamp) IS NULL OR r.created_at <= CAST(:toDate AS timestamp))
        
        ORDER BY r.created_at DESC
    """, countQuery = """
        SELECT count(*) 
        FROM disc_detailed_reports r
        JOIN disc_test_attempts a ON r.disc_test_attempt_id = a.id
        JOIN users u ON a.user_id = u.id
        JOIN student_profiles sp ON sp.user_id = u.id
        WHERE 
            (CAST(:status AS text) IS NULL OR r.status = CAST(:status AS text))
            AND (
                r.locked_by IS NULL
                OR r.locked_by = :currentUserId
                OR r.locked_at < CAST(:expiryTime AS timestamp)
            )
            AND (
                CAST(:keyword AS text) IS NULL 
                OR LOWER(sp.full_name) LIKE LOWER(CAST(:keyword AS text)) 
                OR LOWER(u.email) LIKE LOWER(CAST(:keyword AS text))
            )
            AND (CAST(:fromDate AS timestamp) IS NULL OR r.created_at >= CAST(:fromDate AS timestamp))
            AND (CAST(:toDate AS timestamp) IS NULL OR r.created_at <= CAST(:toDate AS timestamp))
    """, nativeQuery = true)
    Page<DiscReportProjection> findAvailableReportsWithFilters(
            @Param("status") String status,
            @Param("keyword") String keyword,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            @Param("currentUserId") Long currentUserId,
            @Param("expiryTime") LocalDateTime expiryTime,
            Pageable pageable
    );

    // Giữ lại hàm cũ nếu các chỗ khác trong code đang gọi (để tránh lỗi compile)
    @Query(value = "SELECT r.id AS reportId, a.id AS attemptId, sp.full_name AS userName, u.email AS email, " +
            "CAST(a.basic_result ->> 'dominantType' AS VARCHAR) AS dominantType, t.target_type AS targetType, " +
            "r.status AS status, r.created_at AS createdAt FROM disc_detailed_reports r " +
            "JOIN disc_test_attempts a ON r.disc_test_attempt_id = a.id " +
            "JOIN users u ON a.user_id = u.id JOIN student_profiles sp ON sp.user_id = u.id " +
            "JOIN disc_tests t ON a.disc_test_id = t.id " +
            "WHERE (CAST(:status AS text) IS NULL OR r.status = CAST(:status AS text)) " +
            "ORDER BY r.created_at DESC", nativeQuery = true)
    Page<DiscReportProjection> findAllReports(@Param("status") String status, Pageable pageable);
}