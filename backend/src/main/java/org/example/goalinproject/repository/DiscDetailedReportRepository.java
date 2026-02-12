package org.example.goalinproject.repository;

import org.example.goalinproject.disc.enums.ReportStatus;
import org.example.goalinproject.disc.test.dto.projection.DiscReportProjection;
import org.example.goalinproject.disc.test.dto.response.DiscReportListResponse;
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

    // Tìm các báo cáo theo trạng thái (VD: Lấy list các bài đang 'pending_review' để Admin duyệt)
    List<DiscDetailedReport> findByStatus(ReportStatus status);

    // JPQL: Chọn trực tiếp vào DTO, Join bảng để lấy tên User
    // :status IS NULL OR ... giúp query linh động: truyền null thì lấy tất cả, truyền status thì lọc
    // Trong Repository Interface
    @Query(value = """
    SELECT 
        r.id AS reportId,
        a.id AS attemptId,
        sp.full_name AS userName,
        u.email AS email,
        CAST(a.basic_result ->> 'dominantType' AS VARCHAR) AS dominantType,
        t.target_type AS targetType,
        r.status AS status,
        r.created_at AS createdAt
    FROM disc_detailed_reports r
    JOIN disc_test_attempts a ON r.disc_test_attempt_id = a.id
    JOIN users u ON a.user_id = u.id
    JOIN student_profiles sp ON sp.user_id = u.id
    JOIN disc_tests t ON a.disc_test_id = t.id
    
    -- [SỬA LỖI TẠI ĐÂY]: Ép kiểu tham số :status về text
    WHERE (CAST(:status AS text) IS NULL OR r.status = CAST(:status AS text))
    
    ORDER BY r.created_at DESC
""", countQuery = """
    SELECT count(*) 
    FROM disc_detailed_reports r
    JOIN disc_test_attempts a ON r.disc_test_attempt_id = a.id
    JOIN users u ON a.user_id = u.id
    JOIN student_profiles sp ON sp.user_id = u.id
    -- [SỬA LỖI TẠI ĐÂY CẢ COUNT QUERY NỮA]
    WHERE (CAST(:status AS text) IS NULL OR r.status = CAST(:status AS text))
""", nativeQuery = true)
// Thay tham số ReportStatus -> String
    Page<DiscReportProjection> findAllReports(@Param("status") String status, Pageable pageable);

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
            r.locked_by AS lockedBy,      -- [MỚI] Lấy thêm info để hiển thị (tùy chọn)
            r.locked_at AS lockedAt       -- [MỚI]
        FROM disc_detailed_reports r
        JOIN disc_test_attempts a ON r.disc_test_attempt_id = a.id
        JOIN users u ON a.user_id = u.id
        JOIN student_profiles sp ON sp.user_id = u.id
        JOIN disc_tests t ON a.disc_test_id = t.id
        
        WHERE 
            -- 1. Lọc theo trạng thái (Logic cũ của bạn)
            (CAST(:status AS text) IS NULL OR r.status = CAST(:status AS text))
            
            AND (
                -- 2. LOGIC AVAILABLE:
                r.locked_by IS NULL                       -- A. Chưa ai khóa
                OR r.locked_by = :currentUserId           -- B. Hoặc do chính mình đang khóa
                OR r.locked_at < CAST(:expiryTime AS timestamp) -- C. Hoặc khóa đã hết hạn (quá 15p)
            )
        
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
    """, nativeQuery = true)
    Page<DiscReportProjection> findAvailableReports(
            @Param("status") String status,
            @Param("currentUserId") Long currentUserId,
            @Param("expiryTime") LocalDateTime expiryTime,
            Pageable pageable
    );
}
