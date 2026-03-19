package org.example.goalinproject.repository;

import org.example.goalinproject.coaching_group.enums.WithdrawalStatus;
import org.example.goalinproject.entity.WithdrawalRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WithdrawalRequestRepository extends JpaRepository<WithdrawalRequest, Long> {
    List<WithdrawalRequest> findAllByOrderByCreatedAtDesc();

    // Lấy theo trạng thái (Ví dụ: Chỉ lấy PENDING), mới nhất lên đầu
    List<WithdrawalRequest> findByStatusOrderByCreatedAtDesc(WithdrawalStatus status);
}
