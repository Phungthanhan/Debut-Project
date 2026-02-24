package org.example.goalinproject.repository;

import org.example.goalinproject.entity.SubstituteInvitation;
import org.example.goalinproject.entity.SubstituteRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubstituteRequestRepository extends JpaRepository<SubstituteRequest, Long> {

    // ✅ Cập nhật câu query: Đổi i.request.id thành i.requestId
    @Query("SELECT i FROM SubstituteInvitation i WHERE i.requestId = :requestId")
    List<SubstituteInvitation> findAllInvitationsByRequestId(@Param("requestId") Long requestId);
}
