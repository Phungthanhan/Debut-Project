package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmMarketingInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CrmMarketingInteractionRepository extends JpaRepository<CrmMarketingInteraction, Long> {

    // Lịch sử của 1 Khách hàng (Sắp xếp mới nhất lên đầu)
    List<CrmMarketingInteraction> findByLeadIdOrderByCreatedAtDesc(Long leadId);

    // Thống kê của 1 Campaign (Sắp xếp mới nhất lên đầu)
    List<CrmMarketingInteraction> findByCampaignIdOrderByCreatedAtDesc(Long campaignId);

    @Query(value = """
        SELECT 
            CAST(interacted_at AS DATE) AS interact_date,
            COUNT(DISTINCT CASE WHEN interaction_type IN ('EMAIL_DELIVERED', 'ZALO_DELIVERED', 'SMS_DELIVERED') THEN lead_id END) as delivered,
            COUNT(DISTINCT CASE WHEN interaction_type IN ('EMAIL_OPENED', 'ZALO_READ') THEN lead_id END) as opens,
            COUNT(DISTINCT CASE WHEN interaction_type = 'EMAIL_CLICKED' THEN lead_id END) as clicks,
            COUNT(DISTINCT CASE WHEN interaction_type IN ('EMAIL_BOUNCED', 'EMAIL_SPAM', 'ZALO_FAILED', 'SMS_FAILED') THEN lead_id END) as failed
        FROM crm_marketing_interactions 
        WHERE campaign_id = :campaignId 
          AND interacted_at >= :startDate 
          AND interacted_at <= :endDate
        GROUP BY CAST(interacted_at AS DATE)
        ORDER BY interact_date ASC
        """, nativeQuery = true)
    List<Object[]> getCampaignAnalyticsChart(
            @Param("campaignId") Long campaignId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT COUNT(i) FROM CrmMarketingInteraction i WHERE i.interactionType LIKE '%_DELIVERED' AND CAST(i.interactedAt AS DATE) = CURRENT_DATE")
    long countMessagesSentToday();

    // Lấy 50 hoạt động mới nhất toàn hệ thống
    List<CrmMarketingInteraction> findTop50ByOrderByCreatedAtDesc();

    boolean existsByLeadIdAndCampaignIdAndInteractionType(Long leadId, Long campaignId, String interactionType);
}
