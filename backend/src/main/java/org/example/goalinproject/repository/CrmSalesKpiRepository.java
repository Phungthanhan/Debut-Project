package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmSalesKpi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrmSalesKpiRepository extends JpaRepository<CrmSalesKpi, Long> {

    // Lấy KPI của cả đội theo Loại kỳ và Giá trị kỳ
    List<CrmSalesKpi> findByPeriodTypeAndTargetPeriod(String periodType, String targetPeriod);

    // Check xem nhân viên đã được giao KPI trong kỳ này chưa
    Optional<CrmSalesKpi> findBySalesIdAndPeriodTypeAndTargetPeriod(Long salesId, String periodType, String targetPeriod);
}