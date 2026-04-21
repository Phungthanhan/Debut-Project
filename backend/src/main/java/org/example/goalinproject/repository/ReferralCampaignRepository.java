package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ReferralCampaign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ReferralCampaignRepository extends JpaRepository<ReferralCampaign, Long> {

    // Common
    @Query(value = "SELECT * FROM referral_campaigns WHERE is_active = true AND start_at <= :now AND (end_at IS NULL OR end_at >= :now) ORDER BY id DESC LIMIT 1", nativeQuery = true)
    Optional<ReferralCampaign> findActiveCampaign(@Param("now") LocalDateTime now);

    // // Common
    //    @Query("SELECT c FROM ReferralCampaign c WHERE c.isActive = true AND c.startAt <= :now AND (c.endAt IS NULL OR c.endAt >= :now)")
    //    Optional<ReferralCampaign> findActiveCampaign(LocalDateTime now);

    // Super Admin
    boolean existsByName(String name);

    @Query("SELECT c FROM ReferralCampaign c WHERE " +
            "(:isActive IS NULL OR c.isActive = :isActive)")
    Page<ReferralCampaign> findAllByFilters(Boolean isActive, Pageable pageable);

    // 🔥 THÊM DÒNG NÀY: Dùng cho hàm Update (Sửa) - Kiểm tra xem tên đã tồn tại nhưng bỏ qua chính ID của nó
    boolean existsByNameAndIdNot(String name, Long id);
}