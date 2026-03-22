package org.example.goalinproject.repository;

import org.example.goalinproject.coaching_group.enums.WalletTransactionType;
import org.example.goalinproject.entity.UserWallet;
import org.example.goalinproject.entity.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {
    List<WalletTransaction> findByWalletIdOrderByCreatedAtDesc(Long walletId);

    // Lấy giao dịch nạp tiền gần nhất của ví này
    Optional<WalletTransaction> findFirstByWalletIdAndTransactionTypeOrderByCreatedAtDesc(Long walletId, WalletTransactionType type);

    // Tính tổng tiền đã từng Nạp (DEPOSIT) hoặc Hoàn (REFUND) vào ví
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM WalletTransaction t WHERE t.walletId = :walletId AND t.transactionType IN :types")
    BigDecimal sumHistoricalInflow(@Param("walletId") Long walletId, @Param("types") List<WalletTransactionType> types);
}
