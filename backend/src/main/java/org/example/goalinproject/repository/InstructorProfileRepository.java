
package org.example.goalinproject.repository;

import org.example.goalinproject.entity.InstructorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
@Repository
public interface InstructorProfileRepository extends JpaRepository<InstructorProfile, Long> {
    Optional<InstructorProfile> findByUserId(Long userId);
    List<InstructorProfile> findByUserIdIn(Collection<Long> userIds);
    Optional<InstructorProfile> findByUser_Email(String email);

    @Query(value = """
        SELECT i.id FROM instructor_profiles i
        JOIN instructor_availabilities a ON i.id = a.instructor_id
        WHERE 
            (a.is_locked IS NULL OR a.is_locked = false) 
            
            -- Lấy TẤT CẢ các khoảng rảnh có giao với giờ book (Dù chỉ 1 phần)
            AND a.start_time < :endTime 
            AND a.end_time > :startTime
            
            -- FIX 1: Giữ nguyên logic check trùng lịch dạy
            AND NOT EXISTS (
                SELECT 1 FROM class_schedules s 
                LEFT JOIN classes c ON s.class_id = c.id
                WHERE (s.instructor_id = i.id OR c.instructor_id = i.id)
                AND (s.is_cancelled IS NULL OR s.is_cancelled = false)
                AND (s.start_time < :endTime AND s.end_time > :startTime)
            )
            
            -- FIX 2: Giữ nguyên logic check block bị khóa
            AND NOT EXISTS (
                SELECT 1 FROM instructor_availabilities b 
                WHERE b.instructor_id = i.id 
                AND b.is_locked = true
                AND (b.start_time < :endTime AND b.end_time > :startTime)
            )
            
        GROUP BY i.id
        
        -- 🔥 ĐÂY LÀ CHÌA KHÓA: Tính tổng thời gian rảnh hợp lệ so với thời lượng book
        HAVING 
            SUM(EXTRACT(EPOCH FROM (LEAST(a.end_time, CAST(:endTime AS TIMESTAMP)) - GREATEST(a.start_time, CAST(:startTime AS TIMESTAMP)))))
            = EXTRACT(EPOCH FROM (CAST(:endTime AS TIMESTAMP) - CAST(:startTime AS TIMESTAMP)))
            
        ORDER BY 
            (
                SELECT COALESCE(SUM(r.score_change), 0) 
                FROM instructor_internal_ratings r 
                WHERE r.instructor_id = i.id
            ) DESC,
            MIN(a.created_at) ASC 
            
        LIMIT 1
    """, nativeQuery = true)
    List<Long> findBestCandidateIds(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    // Trong InstructorProfileRepository.java

    @Query(value = """
        SELECT DISTINCT i.* FROM instructor_profiles i
        WHERE 
            i.id != :excludeInstructorId 
            
            -- Trạng thái ACTIVE
            AND UPPER(CAST(i.teaching_status AS TEXT)) = 'ACTIVE' 
            
            -- Điểm uy tín đạt chuẩn
            AND COALESCE(i.internal_rating_score, 0) >= :minScore
            
            -- 🔥 ĐIỀU KIỆN MỚI: Phải từng dạy khóa học có cùng Service (Chuyên môn)
            AND EXISTS (
                SELECT 1 FROM classes c_past 
                WHERE c_past.instructor_id = i.id 
                AND c_past.service_id = :serviceId
            )
            
            -- Không bị kẹt lịch dạy khác trong khung giờ này
            AND i.id NOT IN (
                SELECT cs.instructor_id FROM class_schedules cs
                JOIN classes c ON cs.class_id = c.id
                WHERE 
                    (c.status = 'OPEN' OR c.status = 'CONFIRMED')
                    AND cs.instructor_id IS NOT NULL
                    AND cs.is_cancelled = false
                    AND (
                        (cs.start_time < :endTime AND cs.end_time > :startTime)
                    )
            )
    """, nativeQuery = true)
    List<InstructorProfile> findAvailableSubstitutes(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("minScore") Double minScore,
            @Param("excludeInstructorId") Long excludeInstructorId,
            @Param("serviceId") Long serviceId // 🔥 THÊM THAM SỐ NÀY
    );

    @Modifying
    @Transactional
    @Query("DELETE FROM InstructorProfile i WHERE i.user.id = :userId")
    void deleteByUserId(Long userId);
    @Query("SELECT i FROM InstructorProfile i ORDER BY i.internalRatingScore DESC NULLS LAST")
    Page<InstructorProfile> findTopMentors(Pageable pageable);

    // Lấy danh sách tất cả giảng viên đang ở trạng thái ACTIVE
    @Query(value = "SELECT * FROM instructor_profiles WHERE UPPER(CAST(teaching_status AS TEXT)) = 'ACTIVE'", nativeQuery = true)
    List<InstructorProfile> findAllActiveLecturers();
}
