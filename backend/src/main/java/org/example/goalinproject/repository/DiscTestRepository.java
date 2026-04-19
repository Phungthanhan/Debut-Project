//package org.example.goalinproject.repository;
//
//import org.example.goalinproject.disc.enums.AccessLevel;
//import org.example.goalinproject.disc.enums.DiscTargetType;
//import org.example.goalinproject.disc.enums.DiscTestStatus;
//import org.example.goalinproject.entity.DiscTest;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//import java.util.Optional;
//
//@Repository
//public interface DiscTestRepository extends JpaRepository<DiscTest, Long>, JpaSpecificationExecutor<DiscTest> {
//    boolean existsByCode(String code);
//
//    List<DiscTest> findAllByTargetTypeAndAccessLevelAndStatusAndIdNot(
//            DiscTargetType targetType,
//            AccessLevel accessLevel,
//            DiscTestStatus status,
//            Long excludeId
//    );
//
//    @Query("SELECT t FROM DiscTest t WHERE " +
//            "(:keyword IS NULL OR t.title ILIKE %:keyword% OR t.code ILIKE %:keyword%) " +
//            "AND (:accessLevel IS NULL OR t.accessLevel = :accessLevel) " +
//            "AND (:status IS NULL OR t.status = :status)")
//    Page<DiscTest> searchTemplates(
//            @Param("keyword") String keyword,
//            @Param("accessLevel") AccessLevel accessLevel,
//            @Param("status") DiscTestStatus status,
//            Pageable pageable
//    );
//
//    @Query("SELECT d FROM DiscTest d WHERE" +
//            " d.isActive = true AND d.status = 'published' AND d.accessLevel " +
//            "IN :accessLevels ORDER BY d.createdAt DESC")
//    List<DiscTest> findAvailableTests(@Param("accessLevels") List<AccessLevel> accessLevels);
//
//    @Query("SELECT d FROM DiscTest d WHERE d.id = :id AND d.isActive = true AND d.status = 'published'")
//    Optional<DiscTest> findAvailableTestById(@Param("id") Long id);
//
//    Optional<DiscTest> findByShareToken(String shareToken);
//
//    List<DiscTest> findAllByAccessLevelAndStatus(AccessLevel accessLevel, DiscTestStatus status);
//
//
//}
package org.example.goalinproject.repository;

import org.example.goalinproject.disc.enums.AccessLevel;
import org.example.goalinproject.disc.enums.DiscTargetType;
import org.example.goalinproject.disc.enums.DiscTestStatus;
import org.example.goalinproject.entity.DiscTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiscTestRepository extends JpaRepository<DiscTest, Long>, JpaSpecificationExecutor<DiscTest> {

    boolean existsByCode(String code);

    // Dùng để tìm các bài cũ cần gỡ bỏ (Logic "Độc tôn")
    List<DiscTest> findAllByTargetTypeAndAccessLevelAndStatusAndIdNot(
            DiscTargetType targetType,
            AccessLevel accessLevel,
            DiscTestStatus status,
            Long excludeId
    );

    // Tìm tất cả các bài test được clone từ bài test gốc này
    List<DiscTest> findAllByParentTemplateId(Long parentTemplateId);

    // [QUAN TRỌNG] Cập nhật hàm search để hỗ trợ lọc theo người tạo
    // Logic:
    // - Nếu createdBy == null (là Admin) -> lấy hết.
    // - Nếu createdBy != null (là NV) -> chỉ lấy bài của người đó.
    @Query("SELECT t FROM DiscTest t WHERE " +
            "(:keyword IS NULL OR t.title ILIKE %:keyword% OR t.code ILIKE %:keyword%) " +
            "AND (:accessLevel IS NULL OR t.accessLevel = :accessLevel) " +
            "AND (:status IS NULL OR t.status = :status) " +
            "AND (:createdBy IS NULL OR t.createdBy = :createdBy)") // <--- DÒNG MỚI THÊM
    Page<DiscTest> searchTemplates(
            @Param("keyword") String keyword,
            @Param("accessLevel") AccessLevel accessLevel,
            @Param("status") DiscTestStatus status,
            @Param("createdBy") Long createdBy, // <--- THÊM THAM SỐ NÀY
            Pageable pageable
    );

    // Query lấy danh sách bài test hiển thị cho Client (Người dùng cuối)
    @Query("SELECT d FROM DiscTest d WHERE" +
            " d.isActive = true AND d.status = 'PUBLISHED' AND d.accessLevel " +
            "IN :accessLevels ORDER BY d.createdAt DESC")
    List<DiscTest> findAvailableTests(@Param("accessLevels") List<AccessLevel> accessLevels);

    // Query lấy chi tiết bài test cho Client (để làm bài)
    @Query("SELECT d FROM DiscTest d WHERE d.id = :id AND d.isActive = true AND d.status = 'PUBLISHED'")
    Optional<DiscTest> findAvailableTestById(@Param("id") Long id);

    Optional<DiscTest> findByShareToken(String shareToken);

    List<DiscTest> findAllByAccessLevelAndStatus(AccessLevel accessLevel, DiscTestStatus status);
}