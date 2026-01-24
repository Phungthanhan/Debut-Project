package org.example.goalinproject.system_governance.repository;

import org.example.goalinproject.disc.enums.VerificationChannel;
import org.example.goalinproject.entity.VerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface VerificationCodeRepository extends JpaRepository<VerificationCode, Long> {

    // Thay thế cái hàm dài ngoằng bằng @Query này cho an toàn và dễ debug
    @Query("SELECT v FROM VerificationCode v " +
            "WHERE v.identifier = :identifier " +
            "AND v.code = :code " +
            "AND v.channel = :channel " +
            "AND (v.isUsed = false OR v.isUsed IS NULL) " + // Handle cả trường hợp null cho chắc
            "AND v.expiryTime > :now " +
            "ORDER BY v.createdAt DESC " +
            "LIMIT 1")
    Optional<VerificationCode> findValidCode(
            @Param("identifier") String identifier,
            @Param("code") String code,
            @Param("channel") VerificationChannel channel,
            @Param("now") LocalDateTime now
    );
}