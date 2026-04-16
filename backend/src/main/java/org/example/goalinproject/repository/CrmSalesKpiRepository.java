package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmSalesKpi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrmSalesKpiRepository extends JpaRepository<CrmSalesKpi, Long> {

    // Lấy KPI của cả đội theo Loại kỳ và Giá trị kỳ
    List<CrmSalesKpi> findByPeriodTypeAndTargetPeriod(String periodType, String targetPeriod);

    // Check xem nhân viên đã được giao KPI trong kỳ này chưa
    Optional<CrmSalesKpi> findBySalesIdAndPeriodTypeAndTargetPeriod(Long salesId, String periodType, String targetPeriod);

    // 🌟 THÊM HÀM NÀY: Khóa KPI của toàn đội trong 1 kỳ
    @Modifying
    @Query("UPDATE CrmSalesKpi k SET k.status = 'LOCKED' WHERE k.periodType = :periodType AND k.targetPeriod = :targetPeriod")
    void lockKpisByPeriod(@Param("periodType") String periodType, @Param("targetPeriod") String targetPeriod);

    Optional<CrmSalesKpi> findTopBySalesIdAndPeriodTypeAndTargetPeriodAndStatusOrderByCreatedAtDesc(
            Long salesId, String periodType, String targetPeriod, String status);

    Optional<CrmSalesKpi> findTopBySalesIdAndPeriodTypeAndTargetPeriodAndStatusInOrderByCreatedAtDesc(
            Long salesId, String periodType, String targetPeriod, List<String> statuses);
}