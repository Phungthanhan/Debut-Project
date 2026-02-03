package org.example.goalinproject.enrollment.repository;

import org.example.goalinproject.entity.ServiceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EnrollmentServiceRepository extends JpaRepository<ServiceEntity, Long> {

    // 🔥 LOGIC CHUẨN:
    // 1. Cột s.name đã là VARCHAR -> Dùng trực tiếp LOWER(s.name) (Gọn gàng).
    // 2. Tham số :typeCode và :search -> Vẫn phải CAST(... AS TEXT) để Postgres hiểu khi nó bị NULL.

    @Query(value = "SELECT s.* FROM services s " +
            "LEFT JOIN class_types ct ON s.class_type_id = ct.id " +
            "WHERE (CAST(:typeCode AS TEXT) IS NULL OR ct.code = CAST(:typeCode AS TEXT)) " +
            "AND (CAST(:search AS TEXT) IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', CAST(:search AS TEXT), '%'))) " +
            "AND s.is_active = true AND s.is_public = true",

            countQuery = "SELECT count(*) FROM services s " +
                    "LEFT JOIN class_types ct ON s.class_type_id = ct.id " +
                    "WHERE (CAST(:typeCode AS TEXT) IS NULL OR ct.code = CAST(:typeCode AS TEXT)) " +
                    "AND (CAST(:search AS TEXT) IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', CAST(:search AS TEXT), '%'))) " +
                    "AND s.is_active = true AND s.is_public = true",
            nativeQuery = true)
    Page<ServiceEntity> searchPackages(
            @Param("typeCode") String typeCode,
            @Param("search") String search,
            Pageable pageable
    );
}