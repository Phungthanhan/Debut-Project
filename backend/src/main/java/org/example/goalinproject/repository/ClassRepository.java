package org.example.goalinproject.repository;

import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.entity.ClassEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ClassRepository extends JpaRepository<ClassEntity, Long> {

    // 1. Tìm lớp theo Gói và Thời gian (Dùng cho API User xem detail gói)
    @Query("SELECT c FROM ClassEntity c " +
            "WHERE c.serviceId = :packageId " +
            "AND c.status = 'OPEN' " +
            "AND (c.registrationDeadline IS NULL OR c.registrationDeadline > :now)")
    List<ClassEntity> findClassesByPackage(@Param("packageId") Long packageId,
                                           @Param("now") LocalDateTime now);

    // 2. Tìm lớp public sắp diễn ra (Logic đơn giản)
    Page<ClassEntity> findByStatus(ClassStatus status, Pageable pageable);

    @Query("SELECT c FROM ClassEntity c " +
            "WHERE c.serviceId = :serviceId " +
            "AND c.status = :status " +
            "AND (c.registrationDeadline IS NULL OR c.registrationDeadline > :now) " + // Check thời gian
            "ORDER BY c.registrationDeadline ASC") // Sắp xếp lớp sắp hết hạn lên đầu (hoặc c.createdAt DESC)
    List<ClassEntity> findAvailableClassesByService(
            @Param("serviceId") Long serviceId,
            @Param("status") ClassStatus status,
            @Param("now") LocalDateTime now
    );


    // 3. Tìm theo serviceId (Logic đơn giản)
    List<ClassEntity> findByServiceIdAndStatus(Long serviceId, ClassStatus status);

    // 4. Tìm kiếm nâng cao (SEARCH - Native Query)
    // 🔥 MERGED TỪ ENROLLMENT REPO
    @Query(value = "SELECT * FROM classes c WHERE " +
            "(:serviceId IS NULL OR c.service_id = :serviceId) AND " +
            "(:instructorId IS NULL OR c.instructor_id = :instructorId) AND " +
            "(CAST(:status AS TEXT) IS NULL OR c.status = CAST(:status AS TEXT))",
            countQuery = "SELECT count(*) FROM classes c WHERE " +
                    "(:serviceId IS NULL OR c.service_id = :serviceId) AND " +
                    "(:instructorId IS NULL OR c.instructor_id = :instructorId) AND " +
                    "(CAST(:status AS TEXT) IS NULL OR c.status = CAST(:status AS TEXT))",
            nativeQuery = true)
    Page<ClassEntity> searchClasses(
            @Param("serviceId") Long serviceId,
            @Param("instructorId") Long instructorId,
            @Param("status") String status,
            Pageable pageable
    );



    @Query("SELECT c FROM ClassEntity c WHERE " +
            "(LOWER(c.title) LIKE LOWER(CONCAT('%', COALESCE(:keyword, ''), '%'))) " +
            "AND (:#{#status == null} = true OR c.status = :status)")
    Page<ClassEntity> searchClasses(
            @Param("keyword") String keyword,
            @Param("status") ClassStatus status,
            Pageable pageable
    );

    @Query(value = "SELECT * FROM classes c WHERE " +
            "(:serviceId IS NULL OR c.service_id = :serviceId) AND " +
            "(:instructorId IS NULL OR c.instructor_id = :instructorId) AND " +
            "(CAST(:status AS TEXT) IS NULL OR c.status = CAST(:status AS TEXT)) AND " +
            // Thêm điều kiện: Deadline phải lớn hơn thời gian hiện tại
            "(c.registration_deadline IS NULL OR c.registration_deadline > :now)",

            countQuery = "SELECT count(*) FROM classes c WHERE " +
                    "(:serviceId IS NULL OR c.service_id = :serviceId) AND " +
                    "(:instructorId IS NULL OR c.instructor_id = :instructorId) AND " +
                    "(CAST(:status AS TEXT) IS NULL OR c.status = CAST(:status AS TEXT)) AND " +
                    "(c.registration_deadline IS NULL OR c.registration_deadline > :now)",
            nativeQuery = true)
    Page<ClassEntity> searchClassesAvailable(
            @Param("serviceId") Long serviceId,
            @Param("instructorId") Long instructorId,
            @Param("status") String status,
            @Param("now") LocalDateTime now, // Truyền thời gian hiện tại vào
            Pageable pageable
    );

    // Thêm method này vào Interface ClassRepository
    @Query("SELECT c FROM ClassEntity c WHERE c.status = 'OPEN' AND c.registrationDeadline < :now")
    List<ClassEntity> findExpiredOpenClasses(@Param("now") LocalDateTime now);

    @Query("SELECT (c.targetStudentCount - " +
            "(SELECT COUNT(p) FROM ClassParticipation p WHERE p.classId = c.id AND p.status = 'REGISTERED')) " +
            "FROM ClassEntity c WHERE c.id = :classId")
    Integer getRemainingSlots(@Param("classId") Long classId);

    List<ClassEntity> findByStatusOrderByCreatedAtDesc(ClassStatus status);

    // Tìm lớp theo Trạng thái VÀ Loại lớp
    List<ClassEntity> findByStatusAndClassTypeIdOrderByCreatedAtDesc(ClassStatus status, Long classTypeId);

    // Tìm tất cả lớp theo Loại lớp (dùng khi không truyền status)
    List<ClassEntity> findByClassTypeIdOrderByCreatedAtDesc(Long classTypeId);

    // Đếm số lượng lớp theo Status và ClassType
    long countByStatusAndClassTypeId(org.example.goalinproject.enrollment.enums.ClassStatus status, Long classTypeId);

    List<ClassEntity> findByBlueprintIdAndStatus(Long blueprintId, ClassStatus status);
}