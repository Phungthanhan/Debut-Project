package org.example.goalinproject.repository;

import org.example.goalinproject.entity.SocialAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SocialAccountRepository extends JpaRepository<SocialAccount, Long> {
    // Tìm kiếm xem đã có liên kết này chưa
    Optional<SocialAccount> findByProviderAndProviderId(String provider, String providerId);
}
