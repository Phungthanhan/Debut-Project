package org.example.goalinproject.repository;

import org.example.goalinproject.entity.SocialAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface SocialAccountRepository extends JpaRepository<SocialAccount, Long> {
    // Tìm kiếm xem đã có liên kết này chưa
    Optional<SocialAccount> findByProviderAndProviderId(String provider, String providerId);
}
