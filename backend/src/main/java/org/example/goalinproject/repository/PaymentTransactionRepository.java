package org.example.goalinproject.repository;

import org.example.goalinproject.entity.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    // Lấy giao dịch DISC mới nhất của User này cho bài test này
    Optional<PaymentTransaction> findTopByUserIdAndDiscTestAttemptIdOrderByCreatedAtDesc(Long userId, Long attemptId);
}
