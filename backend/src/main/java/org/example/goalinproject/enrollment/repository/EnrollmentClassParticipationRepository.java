package org.example.goalinproject.enrollment.repository;

import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.ClassParticipation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentClassParticipationRepository extends JpaRepository<ClassParticipation, Long> {
    @Query("SELECT CASE WHEN COUNT(cp) > 0 THEN true ELSE false END " +
            "FROM ClassParticipation cp " +
            "WHERE cp.teachingClass.id = :classId " +
            "AND cp.student.id = :studentId " +
            "AND cp.status IN :statuses")
    boolean existsByClassIdAndStudentIdAndStatusIn(
            @Param("classId") Long classId,
            @Param("studentId") Long studentId,
            @Param("statuses") Collection<ParticipationStatus> statuses
    );
    // 1. Đếm số lượng học viên đã chốt (Giữ nguyên JPQL vì không có tham số null phức tạp)
    @Query("SELECT COUNT(cp) FROM ClassParticipation cp WHERE cp.teachingClass.id = :classId AND cp.status IN ('REGISTERED', 'STUDYING')")
    long countConfirmedParticipants(@Param("classId") Long classId);

    // 2. Check đã học chưa
    boolean existsByStudentIdAndTeachingClassId(Long studentId, Long classId);

    // 3. 🔥 FIX LỖI BƯỚC 5: Chuyển sang Native Query + CAST Text
    @Query(value = "SELECT * FROM class_participations cp WHERE cp.student_id = :studentId " +
            "AND (CAST(:status AS TEXT) IS NULL OR cp.status = CAST(:status AS TEXT))",
            countQuery = "SELECT count(*) FROM class_participations cp WHERE cp.student_id = :studentId " +
                    "AND (CAST(:status AS TEXT) IS NULL OR cp.status = CAST(:status AS TEXT))",
            nativeQuery = true)
    Page<ClassParticipation> findMyClasses(
            @Param("studentId") Long studentId,
            @Param("status") String status,
            Pageable pageable
    );

    // 4. Tìm để lấy link Join (API-043)
    // Sửa lại query một chút để dùng native hoặc JPQL đơn giản
    @Query("SELECT cp FROM ClassParticipation cp WHERE cp.student.id = :studentId " +
            "AND cp.teachingClass.id = :classId " +
            "AND cp.status IN :statuses")
    Optional<ClassParticipation> findByStudentIdAndTeachingClassIdAndStatusIn(
            @Param("studentId") Long studentId,
            @Param("classId") Long classId,
            @Param("statuses") List<ParticipationStatus> statuses
    );
}