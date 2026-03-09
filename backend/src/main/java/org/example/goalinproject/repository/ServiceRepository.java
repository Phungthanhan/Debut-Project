package org.example.goalinproject.repository;

import org.example.goalinproject.enrollment.dto.response.ServiceQueryResult;
import org.example.goalinproject.entity.ServiceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {

    // 1. Lấy gói đang bán (Common)
    List<ServiceEntity> findByIsActiveTrueAndIsPublicTrue();

    // 2. Check trùng code
    boolean existsByCode(String code);

    // 3. Tìm kiếm gói (SEARCH - Native Query)
    // 🔥 MERGED TỪ ENROLLMENT REPO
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
    Page<ServiceEntity> searchPackagess(
            @Param("typeCode") String typeCode,
            @Param("search") String search,
            Pageable pageable
    );

    // 🔥 FIX LỖI TẠI ĐÂY
    // 1. Thêm CAST(:search AS string) để Postgres hiểu đây là text không phải bytea
    // 2. Thêm CAST(s.name AS string) để chắc chắn (phòng hờ driver nhận diện sai cột name)
    @Query("SELECT new org.example.goalinproject.enrollment.dto.response.ServiceQueryResult(s, ct.name) " +
            "FROM ServiceEntity s " +
            "LEFT JOIN ClassType ct ON s.classTypeId = ct.id " +
            // 🔥 FIX 1: Ép kiểu cho typeCode ngay lúc check NULL
            "WHERE (CAST(:typeCode AS string) IS NULL OR CAST(ct.code AS string) = :typeCode) " +
            // 🔥 FIX 2: Ép kiểu cho search ngay lúc check NULL và lúc search
            "AND (CAST(:search AS string) IS NULL OR LOWER(CAST(s.name AS string)) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))) " +
            "AND s.isActive = true AND s.isPublic = true")
    Page<ServiceQueryResult> searchPackages(
            @Param("typeCode") String typeCode,
            @Param("search") String search,
            Pageable pageable
    );
}