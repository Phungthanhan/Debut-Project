package org.example.goalinproject.repository;

import org.example.goalinproject.entity.DiscTestAttempt;
import org.example.goalinproject.disc.enums.DiscAttemptStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface DiscTestAttemptRepository extends JpaRepository<DiscTestAttempt, Long> {

    // --- 1. NHÓM QUERY CHO DANH SÁCH (MODULE 4.2) ---

    /**
     * Lấy danh sách bài làm của một Template cụ thể (Có phân trang)
     * Dùng cho API: GET /admin/disc/templates/{id}/attempts
     */
    Page<DiscTestAttempt> findAllByDiscTestId(Long discTestId, Pageable pageable);

    /**
     * Lấy lịch sử làm bài của một User cụ thể (Có phân trang)
     * Dùng cho API: GET /me/disc-history (Sau này user xem lại bài của mình)
     */
    Page<DiscTestAttempt> findAllByUserId(Long userId, Pageable pageable);


    // --- 2. NHÓM QUERY CHO THỐNG KÊ (MODULE 4.1) ---

    /**
     * Đếm tổng số lượt tham gia (Bao gồm cả draft)
     */
    long countByDiscTestId(Long discTestId);

    /**
     * Đếm số lượt đã hoàn thành (Status = SCORED)
     * JPA sẽ tự động map Enum status sang chuỗi trong DB để so sánh
     */
    long countByDiscTestIdAndStatus(Long discTestId, DiscAttemptStatus status);

    /**
     * Tìm nhóm tính cách phổ biến nhất (Native Query xử lý JSONB)
     * Logic:
     * 1. Lấy value của key 'dominant' trong cột basic_result (cú pháp ->>)
     * 2. Chỉ tính các bài đã chấm (SCORED)
     * 3. Group lại, đếm số lượng, sắp xếp giảm dần và lấy top 1
     */
    @Query(value = """
        SELECT basic_result ->> 'dominant' as type
        FROM disc_test_attempts
        WHERE disc_test_id = :discTestId 
          AND status = 'scored' 
          AND basic_result IS NOT NULL
        GROUP BY basic_result ->> 'dominant'
        ORDER BY COUNT(*) DESC 
        LIMIT 1
        """, nativeQuery = true)
    String findMostCommonType(@Param("discTestId") Long discTestId);

    @Query("SELECT a FROM DiscTestAttempt a " +
            "WHERE (a.userId = COALESCE(:userId, a.userId)) " +
            "AND (a.discTest.id = COALESCE(:templateId, a.discTest.id)) " +
            "AND (a.status = COALESCE(:status, a.status)) " +
            // Với so sánh lớn hơn/nhỏ hơn, ta dùng logic chặn đầu/đuôi
            // Nếu fromDate NULL -> lấy ngày siêu nhỏ (hoặc chính createdAt) để luôn đúng
            "AND (a.createdAt >= COALESCE(:fromDate, a.createdAt)) " +
            "AND (a.createdAt <= COALESCE(:toDate, a.createdAt))")
    Page<DiscTestAttempt> searchAttempts(
            @Param("userId") Long userId,
            @Param("templateId") Long templateId,
            @Param("status") DiscAttemptStatus status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable
    );


    // --- 3. NHÓM QUERY HỖ TRỢ NGHIỆP VỤ KHÁC ---

    /**
     * Kiểm tra xem User này đã làm bài test này chưa (nếu chỉ cho làm 1 lần)
     */
    boolean existsByUserIdAndDiscTestId(Long userId, Long discTestId);

    /**
     * Tìm bài làm mới nhất của User cho bài test này (để resume nếu đang làm dở)
     */
    Optional<DiscTestAttempt> findTopByUserIdAndDiscTestIdOrderByCreatedAtDesc(Long userId, Long discTestId);
}
