package org.example.goalinproject.repository;

import org.example.goalinproject.entity.Voucher;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {
    Optional<Voucher> findByCode(String code);

    // [MỚI] Tìm Voucher theo Code và Status (Dùng để validate nhanh xem voucher có ACTIVE không)
    Optional<Voucher> findByCodeAndStatus(String code, VoucherStatus status);

    // 🔥 FIX LỖI: Sử dụng :#{#status} để Spring xử lý null check chuẩn xác cho Postgres
    @Query("SELECT v FROM Voucher v WHERE " +
            "(LOWER(v.code) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
            "(:#{#status} IS NULL OR v.status = :status)")
    Page<Voucher> searchVouchers(
            @Param("keyword") String keyword,
            @Param("status") VoucherStatus status,
            Pageable pageable
    );

//    @Modifying
//    @Query("UPDATE Voucher v SET v.usedCount = v.usedCount + 1 " +
//            "WHERE v.id = :id AND (v.usageLimit IS NULL OR v.usedCount < v.usageLimit)")
//    int incrementUsageCount(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query("UPDATE Voucher v SET v.usedCount = v.usedCount + 1 " +
            "WHERE v.id = :voucherId AND v.usedCount < v.usageLimit")
    int incrementUsageCount(Long voucherId);

    @Query("SELECT v FROM Voucher v WHERE v.status = 'ACTIVE' " +
            "AND v.isVisible = true " +
            "AND (v.validFrom IS NULL OR v.validFrom <= :now) " +
            "AND (v.validTo IS NULL OR v.validTo >= :now)")
    List<Voucher> findPublicActiveVouchers(@Param("now") LocalDateTime now);


}