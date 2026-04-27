package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmAutomationCampaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrmAutomationCampaignRepository extends JpaRepository<CrmAutomationCampaign, Long> {
    List<CrmAutomationCampaign> findAllByOrderByIdDesc();
    @Query(value = """
        SELECT 
            c.id AS campaign_id,
            (SELECT COUNT(DISTINCT lead_id) FROM crm_automation_enrollments WHERE campaign_id = c.id) AS enrolled_count,
            (SELECT COUNT(DISTINCT lead_id) FROM crm_marketing_interactions WHERE campaign_id = c.id AND interaction_type IN ('EMAIL_DELIVERED', 'ZALO_DELIVERED', 'SMS_DELIVERED')) AS delivered_count,
            (SELECT COUNT(DISTINCT lead_id) FROM crm_marketing_interactions WHERE campaign_id = c.id AND interaction_type IN ('EMAIL_OPENED', 'ZALO_READ')) AS open_count,
            (SELECT COUNT(DISTINCT lead_id) FROM crm_marketing_interactions WHERE campaign_id = c.id AND interaction_type = 'EMAIL_CLICKED') AS click_count
        FROM crm_automation_campaigns c
        """, nativeQuery = true)
    List<Object[]> getCampaignsWithQuickStats();
}
