package org.example.goalinproject.repository;

import org.example.goalinproject.entity.SubstituteInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubstituteInvitationRepository extends JpaRepository<SubstituteInvitation, Long> {

    // 1. Tìm tất cả lời mời theo ID yêu cầu
    List<SubstituteInvitation> findByRequestId(Long requestId);

    // 2. Tìm lời mời cụ thể (để Accept)
    Optional<SubstituteInvitation> findByRequestIdAndInstructorId(Long requestId, Long instructorId);
}