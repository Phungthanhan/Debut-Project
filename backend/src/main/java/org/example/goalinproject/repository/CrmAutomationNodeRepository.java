package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmAutomationNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CrmAutomationNodeRepository extends JpaRepository<CrmAutomationNode, Long> {

    /**
     * Lấy toàn bộ danh sách Node thuộc về một Campaign
     */
    List<CrmAutomationNode> findByCampaignId(Long campaignId);

    /**
     * Xóa toàn bộ Node của một Campaign.
     * Lưu ý: Sử dụng @Modifying và custom @Query để Spring Boot thực thi thẳng
     * câu lệnh DELETE SQL xuống database, giúp tối ưu performance hơn rất nhiều
     * so với việc dùng cơ chế xóa mặc định (select lên rồi mới delete từng record).
     */
    @Modifying
    @Query("DELETE FROM CrmAutomationNode n WHERE n.campaignId = :campaignId")
    void deleteByCampaignId(@Param("campaignId") Long campaignId);
}
