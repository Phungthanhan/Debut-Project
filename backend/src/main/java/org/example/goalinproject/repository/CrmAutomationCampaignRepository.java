package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmAutomationCampaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrmAutomationCampaignRepository extends JpaRepository<CrmAutomationCampaign, Long> {
    List<CrmAutomationCampaign> findAllByOrderByIdDesc();
    @Query(value = "SELECT " +
            "c.id AS campaignId, " +
            "COALESCE((SELECT COUNT(e.id) FROM crm_automation_enrollments e WHERE e.campaign_id = c.id), 0) AS enrolledCount, " +
            "COALESCE((SELECT COUNT(i.id) FROM crm_marketing_interactions i WHERE i.campaign_id = c.id AND i.interaction_type LIKE '%DELIVERED%'), 0) AS deliveredCount, " +
            "COALESCE((SELECT COUNT(i.id) FROM crm_marketing_interactions i WHERE i.campaign_id = c.id AND i.interaction_type LIKE '%OPEN%'), 0) AS openCount, " +
            "COALESCE((SELECT COUNT(i.id) FROM crm_marketing_interactions i WHERE i.campaign_id = c.id AND i.interaction_type LIKE '%CLICK%'), 0) AS clickCount " +
            "FROM crm_automation_campaigns c", nativeQuery = true)
    List<Object[]> getCampaignsWithQuickStats();
}
