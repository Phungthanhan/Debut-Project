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

@Repository
public interface VoucherIssuanceRepository extends JpaRepository<VoucherIssuance, Long> {

    // 🔥 SỬA: Thay findByVoucherId (nếu trước đây Spring Data tự generate từ object)
    // thành tìm theo field voucherId trực tiếp.
    Page<VoucherIssuance> findByVoucherId(Long voucherId, Pageable pageable);

    // 🔥 SỬA: Thay countByVoucherId
    long countByVoucherId(Long voucherId);

    // 🔥 SỬA: Thay existsByVoucherIdAndStudentId
    boolean existsByVoucherIdAndStudentId(Long voucherId, Long studentId);

    @Query("SELECT vi FROM VoucherIssuance vi WHERE vi.usedAt IS NULL AND vi.createdAt < :timeout")
    List<VoucherIssuance> findAbandonedIssuances(@Param("timeout") LocalDateTime timeout);

    // 🔥 FIX LỖI CHÍNH TẠI ĐÂY:
    // Cũ: vi.voucher.id -> Mới: vi.voucherId
    // Cũ: vi.student.id -> Mới: vi.studentId
    @Query("SELECT COUNT(vi) FROM VoucherIssuance vi WHERE vi.voucherId = :voucherId AND vi.studentId = :studentId AND vi.usedAt IS NOT NULL")
    long countUsedByUser(@Param("voucherId") Long voucherId, @Param("studentId") Long studentId);

    // 🔥 SỬA: Tìm theo studentId
    List<VoucherIssuance> findByStudentId(Long studentId);
}