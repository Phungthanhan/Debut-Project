package org.example.goalinproject.repository;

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
    Optional<VerificationCode> findTopByIdentifierAndChannelOrderByCreatedAtDesc(String identifier, String channel);

    @Query(value = "SELECT * FROM verification_codes v " +
            "WHERE v.identifier = :identifier " +
            "AND v.code = :code " +
            "AND v.channel = :#{#channel.name()} " +
            "AND (v.is_used = false OR v.is_used IS NULL) " +
            "AND v.expiry_time > :now " +
            "ORDER BY v.created_at DESC " +
            "LIMIT 1",
            nativeQuery = true)
    Optional<VerificationCode> findValidCode(
            @Param("identifier") String identifier,
            @Param("code") String code,
            @Param("channel") VerificationChannel channel,
            @Param("now") LocalDateTime now
    );

    Optional<VerificationCode> findTopByIdentifierAndPurposeAndIsUsedFalseOrderByCreatedAtDesc(
            String identifier,
            VerificationCode.VerificationPurpose purpose
    );
}
