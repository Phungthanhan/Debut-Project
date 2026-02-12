package org.example.goalinproject.repository;

import org.example.goalinproject.entity.ReferralCampaign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ReferralCampaignRepository extends JpaRepository<ReferralCampaign, Long> {

    // Common
    @Query("SELECT c FROM ReferralCampaign c WHERE c.isActive = true AND c.startAt <= :now AND (c.endAt IS NULL OR c.endAt >= :now)")
    Optional<ReferralCampaign> findActiveCampaign(LocalDateTime now);

    // Super Admin
    boolean existsByName(String name);

    @Query("SELECT c FROM ReferralCampaign c WHERE " +
            "(:isActive IS NULL OR c.isActive = :isActive)")
    Page<ReferralCampaign> findAllByFilters(Boolean isActive, Pageable pageable);
}