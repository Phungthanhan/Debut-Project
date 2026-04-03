package org.example.goalinproject.repository;

import org.example.goalinproject.entity.LmsCertificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface LmsCertificateRepository extends JpaRepository<LmsCertificate, Long> {

    // Kiểm tra xem user đã có chứng chỉ của khóa này chưa
    boolean existsByUserIdAndCourseId(Long userId, Long courseId);

    // Tìm chứng chỉ theo Code
    Optional<LmsCertificate> findByCertificateCode(String certificateCode);

    // Query Native: JOIN lấy chi tiết để Verify (Trả về Map chứa Tên nhân viên & Tên khóa)
    @Query(value = """
    SELECT 
        c.certificate_code AS certificateCode,
        c.course_id AS course_id,
        c.issued_at AS issuedat, -- PostgreSQL sẽ tự mapping sang LocalDateTime/Timestamp
        u.email AS studentEmail,
        co.title AS courseName
    FROM lms_certificates c
    JOIN users u ON c.user_id = u.id
    JOIN affiliate_courses co ON c.course_id = co.id
    WHERE c.certificate_code = :code
""", nativeQuery = true)
    Map<String, Object> getCertificateDetailsForVerification(@Param("code") String code);
    // Lấy danh sách chứng chỉ theo ID Học viên (Sắp xếp mới nhất lên đầu)
    @Query("SELECT c FROM LmsCertificate c WHERE c.userId = :userId ORDER BY c.issuedAt DESC")
    List<LmsCertificate> findByUserIdOrderByIssuedAtDesc(@Param("userId") Long userId);
}