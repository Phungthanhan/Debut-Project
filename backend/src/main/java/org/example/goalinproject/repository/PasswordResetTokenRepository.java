package org.example.goalinproject.repository;

import org.example.goalinproject.entity.PasswordResetToken;
import org.example.goalinproject.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);

    void deleteByUser(User user); // Để xóa token cũ nếu user request nhiều lần
}
