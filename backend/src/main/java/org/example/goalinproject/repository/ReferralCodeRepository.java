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
import java.util.Optional;

@Repository
public interface ReferralCodeRepository extends JpaRepository<ReferralCode, Long> {

    // --- CÁC HÀM CŨ CỦA MODULE REFERRAL ---
    Optional<ReferralCode> findByOwnerId(Long ownerId); // Fix: owner -> ownerId
    Optional<ReferralCode> findByCode(String code);
    boolean existsByCode(String code);

    // --- CÁC HÀM CỦA SUPER ADMIN (ĐÃ FIX QUERY THEO ID) ---

    // 1. Search (Native Query giữ nguyên vì native không quan tâm mapping entity object/id)
    @Query(value = "SELECT r.* FROM referral_codes r WHERE " +
            "(CAST(:keyword AS text) IS NULL OR r.code ILIKE CONCAT('%', CAST(:keyword AS text), '%')) AND " +
            "(:isActive IS NULL OR r.is_active = :isActive) " +
            "ORDER BY r.id DESC",
            countQuery = "SELECT COUNT(r.id) FROM referral_codes r WHERE " +
                    "(CAST(:keyword AS text) IS NULL OR r.code ILIKE CONCAT('%', CAST(:keyword AS text), '%')) AND " +
                    "(:isActive IS NULL OR r.is_active = :isActive)",
            nativeQuery = true)
    Page<ReferralCode> search(@Param("keyword") String keyword, @Param("isActive") Boolean isActive, Pageable pageable);

    // 2. Top Referrers
    // 🔥 Fix: p.referralCode -> p.referralCodeId (Vì transaction lưu ID)
    // Lưu ý: Kết quả trả về là List<Long> (ID của code), Service sẽ phải findById sau.
    @Query("SELECT p.referralCodeId FROM PaymentTransaction p " +
            "WHERE p.status = 'PAID' AND p.referralCodeId IS NOT NULL " +
            "GROUP BY p.referralCodeId " +
            "ORDER BY COUNT(p) DESC")
    List<Long> findTopReferrerIds(Pageable pageable);

    // 3. Tổng doanh thu
    // 🔥 Fix: p.referralCode -> p.referralCodeId
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM PaymentTransaction p WHERE p.referralCodeId IS NOT NULL AND p.status = 'PAID'")
    BigDecimal calculateTotalRevenue();

    // 4. Tổng hoa hồng (Query bảng Reward -> OK vì Reward đã sửa thành ID)
    @Query("SELECT COALESCE(SUM(rw.rewardValue), 0) FROM ReferralReward rw")
    BigDecimal calculateTotalCommission();

    // 5. Tổng sự kiện
    @Query("SELECT COUNT(e) FROM ReferralEvent e")
    Long countTotalEvents();

    // 6. Tổng đơn thành công
    // 🔥 Fix: p.referralCode -> p.referralCodeId
    @Query("SELECT COUNT(p) FROM PaymentTransaction p WHERE p.referralCodeId IS NOT NULL AND p.status = 'PAID'")
    Long countSuccessfulReferrals();

    // 7. Đếm đơn theo mã cụ thể
    // 🔥 Fix: p.referralCode.id -> p.referralCodeId
    @Query("SELECT COUNT(p) FROM PaymentTransaction p WHERE p.referralCodeId = :codeId AND p.status = 'PAID'")
    Long countTransactionsByCode(@Param("codeId") Long codeId);

    // 8. Tổng hoa hồng theo mã cụ thể
    // 🔥 Fix: rw.referralEvent.referralCode.id -> rw.referralEventId (Phức tạp hơn chút)
    // Vì ReferralReward chỉ lưu referralEventId, ta phải join với bảng Event để lấy codeId
    // Cách tối ưu: Dùng subquery hoặc join ngầm định nếu entity đã map (nhưng entity đang map ID).
    // Dùng query thuần (Native) cho chắc ăn hoặc query qua Event.
    @Query("SELECT COALESCE(SUM(rw.rewardValue), 0) FROM ReferralReward rw, ReferralEvent re " +
            "WHERE rw.referralEventId = re.id AND re.referralCodeId = :codeId")
    BigDecimal sumCommissionByCode(@Param("codeId") Long codeId);
}