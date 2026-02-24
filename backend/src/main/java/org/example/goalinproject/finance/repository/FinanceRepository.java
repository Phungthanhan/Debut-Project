package org.example.goalinproject.finance.repository;

import org.example.goalinproject.entity.PaymentTransaction;
import org.example.goalinproject.finance.dto.RevenueByTimeDto;
import org.example.goalinproject.finance.dto.RevenueByTypeDto;
import org.example.goalinproject.finance.dto.TransactionStatusStatDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FinanceRepository extends JpaRepository<PaymentTransaction, Long> {

    // Dùng GROUP BY 1 và ORDER BY 1 để ám chỉ cột đầu tiên trong SELECT
    @Query("SELECT new org.example.goalinproject.finance.dto.RevenueByTimeDto(" +
            "CAST(FUNCTION('TO_CHAR', p.paymentTime, :timeFormat) AS string), SUM(p.amount)) " +
            "FROM PaymentTransaction p " +
            "WHERE p.status = 'PAID' AND p.paymentTime BETWEEN :startDate AND :endDate " +
            "GROUP BY 1 " +
            "ORDER BY 1 ASC")
    List<RevenueByTimeDto> getRevenueByTime(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("timeFormat") String timeFormat);

    @Query("SELECT new org.example.goalinproject.finance.dto.RevenueByTypeDto(" +
            "CAST(p.transactionType AS string), SUM(p.amount), COUNT(p)) " +
            "FROM PaymentTransaction p " +
            "WHERE p.status = 'PAID' AND p.paymentTime BETWEEN :startDate AND :endDate " +
            "GROUP BY CAST(p.transactionType AS string)")
    List<RevenueByTypeDto> getRevenueByType(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT new org.example.goalinproject.finance.dto.TransactionStatusStatDto(" +
            "CAST(p.status AS string), COUNT(p), SUM(p.amount)) " +
            "FROM PaymentTransaction p " +
            "WHERE p.createdAt BETWEEN :startDate AND :endDate " +
            "GROUP BY p.status")
    List<TransactionStatusStatDto> getTransactionStatusStats(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}