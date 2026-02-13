package org.example.goalinproject.repository;

import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.ClassParticipation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassParticipationRepository extends JpaRepository<ClassParticipation, Long> {

    // Hàm đếm số học viên trong một lớp cụ thể với trạng thái nhất định
    // Ví dụ: Đếm số người đang học (STUDYING) trong lớp 1001
    long countByClassIdAndStatus(Long classId, ParticipationStatus status);

    // Hoặc đếm tất cả không quan tâm status
    long countByClassId(Long classId);

    Optional<ClassParticipation> findByStudentIdAndClassId(Long studentId, Long classId);

    List<ClassParticipation> findByClassIdAndStatusIn(Long classId, List<ParticipationStatus> statuses);

    long countByClassIdAndStatusIn(Long classId, List<ParticipationStatus> statuses);
    // 🔥 FIX: Đổi tên method TeachingClassId -> ClassId
    Optional<ClassParticipation> findByStudentIdAndClassIdAndStatusIn(Long studentId, Long classId, List<ParticipationStatus> statuses);

    // 🔥 FIX: Query đếm số lượng học viên đã confirm (Dùng field classId)
    @Query("SELECT COUNT(cp) FROM ClassParticipation cp WHERE cp.classId = :classId AND cp.status = 'REGISTERED'")
    long countConfirmedParticipants(@Param("classId") Long classId);

    // 🔥 FIX: Check tồn tại (Dùng field classId)
    boolean existsByStudentIdAndClassId(Long studentId, Long classId);

    // Query lấy danh sách lớp của tôi (để hiển thị MyClasses)
    @Query("SELECT cp FROM ClassParticipation cp WHERE cp.studentId = :studentId " +
            "AND (:status IS NULL OR cp.status = :status)")
    Page<ClassParticipation> findMyClasses(@Param("studentId") Long studentId,
                                           @Param("status") String status,
                                           Pageable pageable);

    // Các method tìm kiếm khác (nếu có dùng ở Service)
    List<ClassParticipation> findByClassId(Long classId);

    @Query("SELECT cp FROM ClassParticipation cp " +
            "WHERE cp.studentId = :studentId " +
            "AND cp.status <> 'CANCELLED' " +
            "ORDER BY cp.createdAt DESC")
    List<ClassParticipation> findActiveEnrollmentsByStudentId(@Param("studentId") Long studentId);

    List<ClassParticipation> findByStudentIdAndStatus(Long studentId, String status);
}
