package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmAutomationEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CrmAutomationEnrollmentRepository extends JpaRepository<CrmAutomationEnrollment, Long> {

    // Lấy tất cả tiến trình của 1 Lead
    List<CrmAutomationEnrollment> findByLeadId(Long leadId);

    // Kiểm tra xem Lead này đã nằm trong Campaign này và đang chạy chưa (tránh add trùng)
    boolean existsByLeadIdAndCampaignIdAndStatus(Long leadId, Long campaignId, String status);

    // Lấy danh sách khách hàng đang WAITING và đã đến giờ chạy (executeAt <= NOW)
    List<CrmAutomationEnrollment> findByStatusAndExecuteAtLessThanEqual(String status, LocalDateTime currentTime);

    List<CrmAutomationEnrollment> findByCampaignIdAndStatus(Long campaignId, String status);

    // 🌟 Hàm cập nhật hàng loạt để tối ưu hiệu năng (Bulk Update)
    @Modifying
    @Query("UPDATE CrmAutomationEnrollment e SET e.status = 'WAITING', e.executeAt = :now " +
            "WHERE e.campaignId = :campaignId AND e.status = 'FAILED'")
    int retryAllFailedInCampaign(@Param("campaignId") Long campaignId, @Param("now") LocalDateTime now);

    @Modifying
    @Query("DELETE FROM CrmAutomationEnrollment e " +
            "WHERE e.status IN ('COMPLETED', 'CANCELLED') " +
            "AND e.updatedAt < :cutoffDate")
    int deleteOldFinishedEnrollments(@Param("cutoffDate") LocalDateTime cutoffDate);

    // 🌟 THÊM HÀM NÀY VÀO ĐỂ SỬA LỖI CỦA BÁC:
    @Query("SELECT COUNT(e) FROM CrmAutomationEnrollment e WHERE e.status = 'WAITING'")
    long countActiveEnrollments();

    // Kiểm tra xem khách này đã bị nhét vào kịch bản chưa (Chống chạy trùng)
    boolean existsByCampaignIdAndLeadId(Long campaignId, Long leadId);

    void deleteByCampaignId(Long campaignId);

    // Thêm 2 dòng này vào CrmAutomationEnrollmentRepository.java
    long countByCampaignId(Long campaignId);
    long countByCampaignIdAndStatus(Long campaignId, String status);
}
