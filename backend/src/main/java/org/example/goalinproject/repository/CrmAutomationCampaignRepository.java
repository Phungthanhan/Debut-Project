package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmAutomationCampaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CrmAutomationCampaignRepository extends JpaRepository<CrmAutomationCampaign, Long> {
    // JpaRepository đã cung cấp sẵn các hàm chuẩn như findAll(), findById(), save()...
}
