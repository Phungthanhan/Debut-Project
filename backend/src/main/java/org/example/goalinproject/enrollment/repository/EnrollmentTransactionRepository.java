package org.example.goalinproject.enrollment.repository;

import org.example.goalinproject.entity.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface EnrollmentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    // Tìm giao dịch theo mã tham chiếu (TxnRef) gửi sang VNPAY
    Optional<PaymentTransaction> findByTxnRef(String txnRef);
}