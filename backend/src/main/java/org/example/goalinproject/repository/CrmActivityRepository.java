package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CrmActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;

@Repository
public interface CrmActivityRepository extends JpaRepository<CrmActivity, Long> {
    List<CrmActivity> findByLeadIdOrderByCreatedAtDesc(Long leadId);

    @Modifying
    @Query("DELETE FROM CrmActivity a WHERE a.leadId = :leadId")
    void deleteByLeadId(@Param("leadId") Long leadId);

    // 🌟 Lấy Timeline: Đưa bài Ghim lên top, sau đó sắp xếp mới nhất xuống cũ nhất
    List<CrmActivity> findByLeadIdOrderByIsPinnedDescCreatedAtDesc(Long leadId);
}