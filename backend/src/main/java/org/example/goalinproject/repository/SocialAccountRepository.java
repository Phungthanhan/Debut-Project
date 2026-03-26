package org.example.goalinproject.repository;

import org.example.goalinproject.entity.SocialAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
@Repository
public interface SocialAccountRepository extends JpaRepository<SocialAccount, Long> {
    // Tìm kiếm xem đã có liên kết này chưa
    Optional<SocialAccount> findByProviderAndProviderId(String provider, String providerId);

    @Modifying
    @Transactional
    @Query("DELETE FROM SocialAccount s WHERE s.user.id = :userId")
    void deleteByUserId(Long userId);
}
