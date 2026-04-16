package org.example.goalinproject.repository;

import org.example.goalinproject.entity.SubstituteInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface SubstituteInvitationRepository extends JpaRepository<SubstituteInvitation, Long> {

    // 1. Tìm tất cả lời mời theo ID yêu cầu
    List<SubstituteInvitation> findByRequestId(Long requestId);

    // 2. Tìm lời mời cụ thể (để Accept)
    Optional<SubstituteInvitation> findByRequestIdAndInstructorId(Long requestId, Long instructorId);


    @Query("""
        SELECT new map(
            i.requestId as requestId,
            c.title as classTitle,
            i.status as status,
            i.sentAt as sentAt
        )
        FROM SubstituteInvitation i
        JOIN SubstituteRequest r ON i.requestId = r.id
        JOIN ClassEntity c ON r.classId = c.id
        WHERE i.instructorId = :instructorId
        ORDER BY i.sentAt DESC
    """)
    List<Map<String, Object>> getMyInvitations(@Param("instructorId") Long instructorId);
}