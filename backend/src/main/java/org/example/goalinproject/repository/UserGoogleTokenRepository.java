package org.example.goalinproject.repository;

import org.example.goalinproject.entity.UserGoogleToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserGoogleTokenRepository extends JpaRepository<UserGoogleToken, Long> {
    Optional<UserGoogleToken> findByUserId(Long userId);
}
