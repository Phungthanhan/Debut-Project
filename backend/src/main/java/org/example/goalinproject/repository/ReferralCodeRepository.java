package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ReferralCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface ReferralCodeRepository extends JpaRepository<ReferralCode, Long> {


    public interface TopReferrerProjection {
        String getFullName();
        String getEmail();
        Long getTotalReferred();
        BigDecimal getTotalCommission();
    }


    // --- CÁC HÀM CŨ ---
    Optional<ReferralCode> findByOwnerId(Long ownerId); // Fix: owner_user_id trong entity mới
    Optional<ReferralCode> findByCode(String code);
    boolean existsByCode(String code);



    // --- SUPER ADMIN ---

    // 1. Search (Native Query - Giữ nguyên nếu DB cột là is_active)
    @Query(value = "SELECT * FROM referral_codes r WHERE " +
            "(CAST(:keyword AS text) IS NULL OR r.code ILIKE CONCAT('%', CAST(:keyword AS text), '%')) AND " +
            "(:isActive IS NULL OR r.is_active = :isActive) " +
            "ORDER BY r.id DESC",
            countQuery = "SELECT COUNT(*) FROM referral_codes r WHERE " +
                    "(CAST(:keyword AS text) IS NULL OR r.code ILIKE CONCAT('%', CAST(:keyword AS text), '%')) AND " +
                    "(:isActive IS NULL OR r.is_active = :isActive)",
            nativeQuery = true)
    Page<ReferralCode> search(@Param("keyword") String keyword, @Param("isActive") Boolean isActive, Pageable pageable);

    // 2. Top Referrers
    // 🔥 Fix: p.referralCode -> p.referralCodeId
    @Query(value = "SELECT referral_code_id FROM payment_transactions " +
            "WHERE status IN ('PAID', 'paid') AND referral_code_id IS NOT NULL " +
            "GROUP BY referral_code_id " +
            "ORDER BY COUNT(id) DESC",
            nativeQuery = true)
    List<Long> findTopReferrerIds(Pageable pageable);

    // 3. Tổng doanh thu
    // 🔥 Fix: p.referralCodeId
    @Query(value = "SELECT COALESCE(SUM(amount), 0) FROM payment_transactions " +
            "WHERE referral_code_id IS NOT NULL AND status IN ('PAID', 'paid')",
            nativeQuery = true)
    BigDecimal calculateTotalRevenue();

    // 4. Tổng hoa hồng (Query bảng Reward - Đã chuẩn ID)
    @Query("SELECT COALESCE(SUM(rw.rewardValue), 0) FROM ReferralReward rw")
    BigDecimal calculateTotalCommission();

    // 5. Tổng sự kiện
    @Query("SELECT COUNT(e) FROM ReferralEvent e")
    Long countTotalEvents();

    // 6. Tổng đơn thành công
    // 🔥 Fix: p.referralCodeId
    @Query("SELECT COUNT(p) FROM PaymentTransaction p WHERE p.referralCodeId IS NOT NULL AND p.status = 'PAID'")
    Long countSuccessfulReferrals();

    // 7. Đếm đơn theo mã cụ thể
    // 🔥 Fix: p.referralCodeId
    @Query("SELECT COUNT(p) FROM PaymentTransaction p WHERE p.referralCodeId = :codeId AND p.status = 'PAID'")
    Long countTransactionsByCode(@Param("codeId") Long codeId);

    // 8. Tổng hoa hồng theo mã cụ thể
    // 🔥 Fix: rw.referralEvent.referralCode.id -> rw.referralEventId (cần join với bảng Event)
    // Giả sử ReferralReward entity có field `referralEventId`
    // Và ReferralEvent entity có field `referralCodeId`
    @Query("SELECT COALESCE(SUM(rw.rewardValue), 0) FROM ReferralReward rw, ReferralEvent re " +
            "WHERE rw.referralEventId = re.id AND re.referralCodeId = :codeId")
    BigDecimal sumCommissionByCode(@Param("codeId") Long codeId);


    @Query(value = "SELECT " +
            "   u.email AS \"email\", " +
            "   COUNT(DISTINCT pt.id) AS \"totalReferred\", " +
            "   COALESCE(SUM(ct.net_amount), 0) AS \"totalCommission\" " +
            "FROM users u " +
            "JOIN referral_codes rc ON u.id = rc.owner_user_id " +
            "JOIN payment_transactions pt ON rc.id = pt.referral_code_id " +
            "LEFT JOIN commission_transactions ct ON pt.id = ct.order_id " +
            "WHERE pt.status IN ('PAID', 'paid') " +
            "GROUP BY u.id, u.email " +
            "ORDER BY \"totalCommission\" DESC LIMIT :limit",
            nativeQuery = true)
    List<Map<String, Object>> getTopReferrersStatsNative(@Param("limit") int limit);
}