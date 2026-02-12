package org.example.goalinproject.enrollment.repository;

import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.entity.ClassEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentClassRepository extends JpaRepository<ClassEntity, Long> {

    // 1. Tìm theo Service (Giữ nguyên vì không có tham số NULL phức tạp)
    List<ClassEntity> findByServiceIdAndStatus(Long serviceId, ClassStatus status);

    // 2. Tìm kiếm (SEARCH) -> 🔥 SỬA THÀNH NATIVE QUERY ĐỂ ÉP KIỂU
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
            @Param("status") String status, // 🔥 Lưu ý: Truyền String vào native query cho dễ
            Pageable pageable
    );
}