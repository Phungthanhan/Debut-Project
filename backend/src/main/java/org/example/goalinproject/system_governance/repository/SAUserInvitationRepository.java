package org.example.goalinproject.system_governance.repository;

import org.example.goalinproject.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SAUserInvitationRepository extends JpaRepository<UserInvitation, Long> {
    boolean existsByEmailAndStatus(String email, String status);
}