// frontend/src/main/java/org/example/goalinproject/finance/repository/StudentPaymentRepository.java
package org.example.goalinproject.finance.repository;

import org.example.goalinproject.entity.PaymentTransaction;
import org.example.goalinproject.promotion.enums.TransactionStatus; // 🔥 IMPORT ENUM
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentPaymentRepository extends JpaRepository<PaymentTransaction, Long> {

    // Thay đổi String status -> TransactionStatus status
    Page<PaymentTransaction> findByUserIdAndStatusOrderByPaymentTimeDesc(Long userId, TransactionStatus status, Pageable pageable);
}