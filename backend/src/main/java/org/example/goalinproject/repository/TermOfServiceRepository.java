package org.example.goalinproject.repository;

import org.example.goalinproject.entity.TermOfService;
import org.example.goalinproject.terms.enums.TermType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TermOfServiceRepository extends JpaRepository<TermOfService, Long > {
    Optional<TermOfService> findFirstByTermTypeAndReferenceIdIsNullAndIsActiveTrueOrderByCreatedAtDesc(TermType type);

    // Tìm điều khoản đang Active của một Lớp học cụ thể
    Optional<TermOfService> findFirstByTermTypeAndReferenceIdAndIsActiveTrueOrderByCreatedAtDesc(TermType type, Long referenceId);

    // Tắt tất cả các điều khoản cũ khi kích hoạt cái mới
    @Modifying
    @Query("UPDATE TermOfService t SET t.isActive = false WHERE t.termType = :type AND (t.referenceId = :refId OR (t.referenceId IS NULL AND :refId IS NULL))")
    void deactivateOldTerms(@Param("type") TermType type, @Param("refId") Long refId);

    // Thêm dòng này vào repo để lấy danh sách sắp xếp mới nhất lên đầu
    List<TermOfService> findByTermTypeOrderByCreatedAtDesc(TermType termType);

    // 1. Tìm điều khoản Active bằng Type (Bỏ referenceId đi)
    Optional<TermOfService> findFirstByTermTypeAndIsActiveTrueOrderByCreatedAtDesc(TermType termType);

    // 2. Hàm Deactivate (Bỏ referenceId đi)
    @Modifying
    @Query("UPDATE TermOfService t SET t.isActive = false WHERE t.termType = :termType")
    void deactivateOldTermsByType(@Param("termType") TermType termType);
}
