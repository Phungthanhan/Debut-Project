package org.example.goalinproject.repository;

import org.example.goalinproject.entity.WalletOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface WalletOtpRepository extends JpaRepository<WalletOtp, Long> {
    // Lấy cái OTP mới nhất chưa sử dụng của User này
    Optional<WalletOtp> findFirstByUserIdAndIsUsedFalseOrderByExpiryTimeDesc(Long userId);
    @Modifying
    @Query("DELETE FROM WalletOtp o WHERE o.expiryTime < :now")
    int deleteExpiredOtps(@Param("now") LocalDateTime now);
}
