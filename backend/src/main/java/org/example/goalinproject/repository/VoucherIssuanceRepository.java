package org.example.goalinproject.repository;

import org.example.goalinproject.entity.VoucherIssuance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VoucherIssuanceRepository extends JpaRepository<VoucherIssuance, Long> {

    // Tìm lịch sử sử dụng của 1 voucher
    Page<VoucherIssuance> findByVoucherId(Long voucherId, Pageable pageable);

    // Đếm số lần đã dùng
    long countByVoucherId(Long voucherId);

    // Check xem user đã được cấp voucher này chưa (tránh cấp trùng thủ công)
    boolean existsByVoucherIdAndStudentId(Long voucherId, Long studentId);
    @Query("SELECT vi FROM VoucherIssuance vi WHERE vi.usedAt IS NULL AND vi.createdAt < :timeout")
    List<VoucherIssuance> findAbandonedIssuances(@Param("timeout") LocalDateTime timeout);

    // 🔥 [MỚI] Check xem user đã DÙNG THẬT chưa (Chỉ tính những lần usedAt != null)
    @Query("SELECT COUNT(vi) FROM VoucherIssuance vi WHERE vi.voucher.id = :voucherId AND vi.student.id = :studentId AND vi.usedAt IS NOT NULL")
    long countUsedByUser(@Param("voucherId") Long voucherId, @Param("studentId") Long studentId);
    List<VoucherIssuance> findByStudentId(Long studentId);
}