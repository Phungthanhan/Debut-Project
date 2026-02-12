package org.example.goalinproject.repository;

import org.example.goalinproject.entity.UserInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserInvitationRepository extends JpaRepository<UserInvitation, Long> {
    Optional<UserInvitation> findByInviteToken(String inviteToken);
    boolean existsByEmailAndStatus(String email, String status);
}
