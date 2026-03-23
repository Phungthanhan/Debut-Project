package org.example.goalinproject.repository;

import org.example.goalinproject.enrollment.enums.ParticipationStatus;
import org.example.goalinproject.entity.ClassParticipation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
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
    Page<ClassParticipation> findByStudentId(Long studentId, Pageable pageable);

    // 2. Tìm theo trạng thái cụ thể (khi status != null)
    Page<ClassParticipation> findByStudentIdAndStatus(Long studentId, ParticipationStatus status, Pageable pageable);
    // Các method tìm kiếm khác (nếu có dùng ở Service)
    List<ClassParticipation> findByClassId(Long classId);

    @Query("SELECT cp FROM ClassParticipation cp " +
            "WHERE cp.studentId = :studentId " +
            "AND cp.status <> 'CANCELLED' " +
            "ORDER BY cp.createdAt DESC")
    List<ClassParticipation> findActiveEnrollmentsByStudentId(@Param("studentId") Long studentId);

    List<ClassParticipation> findByStudentIdAndStatus(Long studentId, String status);

    // ✅ FIX 2: Tìm theo classId và studentId (đều là Long)
    Optional<ClassParticipation> findByClassIdAndStudentId(Long classId, Long studentId);

    // ✅ FIX 3: Sửa lại JPQL để dùng trực tiếp cp.classId
    @Query("SELECT COUNT(cp) FROM ClassParticipation cp WHERE cp.classId = :classId AND cp.status IN :statuses")
    long countByClassIdAndStatusIn(@Param("classId") Long classId, @Param("statuses") Collection<ParticipationStatus> statuses);

    // ✅ FIX 4: Kiểm tra tồn tại dùng trực tiếp field Long
    boolean existsByClassIdAndStudentId(Long classId, Long studentId);

    // ==========================================
    // CÁC HÀM CUSTOM QUERY
    // ==========================================

    // ✅ FIX 5: Sửa cp.classEntity.id -> cp.classId cho khớp Entity mới
    @Query("SELECT COUNT(cp) FROM ClassParticipation cp WHERE cp.classId = :classId AND cp.status IN ('REGISTERED', 'STUDYING')")
    long countCurrentStudents(@Param("classId") Long classId);

    // ✅ FIX 6: Sửa lại lệnh Delete
    @Modifying
    @Query("DELETE FROM ClassParticipation cp WHERE cp.classId = :classId")
    void deleteByClassId(@Param("classId") Long classId);

    // Helper để tương thích với các Service gọi theo tên cũ ClassEntityId
    default List<ClassParticipation> findByClassEntityId(Long classId) {
        return findByClassId(classId);
    }

    // Tính tổng số học sinh trong phân hệ Coaching Group
    @Query("SELECT COUNT(cp) FROM ClassParticipation cp " +
            "JOIN ClassEntity c ON cp.classId = c.id " +
            "WHERE c.classTypeId = :classTypeId")
    long countTotalStudentsInCoaching(@Param("classTypeId") Long classTypeId);
}