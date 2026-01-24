package org.example.goalinproject.system_governance.repository;

import org.example.goalinproject.entity.ReferralCampaign;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

@Repository
public interface SAReferralCampaignRepository extends JpaRepository<ReferralCampaign, Long> {
    boolean existsByName(String name);
    @Query("SELECT c FROM ReferralCampaign c WHERE " +
            "(:isActive IS NULL OR c.isActive = :isActive)")
    Page<ReferralCampaign> findAllByFilters(Boolean isActive, Pageable pageable);
}
