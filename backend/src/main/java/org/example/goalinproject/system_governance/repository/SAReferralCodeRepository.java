package org.example.goalinproject.system_governance.repository;

import org.example.goalinproject.entity.ReferralCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface SAReferralCodeRepository extends JpaRepository<ReferralCode, Long> {

    // 1. Tìm kiếm (Giữ nguyên)
    @Query("SELECT r FROM ReferralCode r WHERE " +
            "(:keyword IS NULL OR lower(r.code) LIKE lower(concat('%', :keyword, '%'))) AND " +
            "(:isActive IS NULL OR r.isActive = :isActive)")
    Page<ReferralCode> search(@Param("keyword") String keyword, @Param("isActive") Boolean isActive, Pageable pageable);

    // 2. Lấy top mã giới thiệu (Dựa trên số đơn hàng thành công)
    @Query("SELECT p.referralCode FROM PaymentTransaction p " +
            "WHERE p.status = 'paid' " +
            "GROUP BY p.referralCode " +
            "ORDER BY COUNT(p) DESC")
    List<ReferralCode> findTopReferrers(Pageable pageable);

    // 3. Tính tổng doanh thu
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM PaymentTransaction p WHERE p.referralCode IS NOT NULL AND p.status = 'paid'")
    BigDecimal calculateTotalRevenue();

    // 4. Tính tổng hoa hồng toàn hệ thống
    @Query("SELECT COALESCE(SUM(rw.rewardValue), 0) FROM ReferralReward rw")
    BigDecimal calculateTotalCommission();

    // 5. Đếm tổng lượt click (Sự kiện referral)
    @Query("SELECT COUNT(e) FROM ReferralEvent e")
    Long countTotalEvents();

    // 6. Đếm tổng đơn hàng thành công (Referral thành công)
    @Query("SELECT COUNT(p) FROM PaymentTransaction p WHERE p.referralCode IS NOT NULL AND p.status = 'paid'")
    Long countSuccessfulReferrals();

    // --- 🔥 CÁC HÀM MỚI (Để tính chi tiết cho từng người) ---

    // 7. Đếm số khách giới thiệu thành công của MỘT mã cụ thể
    @Query("SELECT COUNT(p) FROM PaymentTransaction p WHERE p.referralCode.id = :codeId AND p.status = 'paid'")
    Long countTransactionsByCode(@Param("codeId") Long codeId);

    // 8. Tính tổng hoa hồng đã trả cho MỘT mã cụ thể (Join: Reward -> Event -> Code)
    @Query("SELECT COALESCE(SUM(rw.rewardValue), 0) FROM ReferralReward rw " +
            "WHERE rw.referralEvent.referralCode.id = :codeId")
    BigDecimal sumCommissionByCode(@Param("codeId") Long codeId);
}