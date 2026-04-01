package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateKpiRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AffiliateKpiRecordRepository extends JpaRepository<AffiliateKpiRecord, Long> {
    // Lấy record KPI mới nhất của User (sắp xếp giảm dần theo ID hoặc CreatedAt)
    Optional<AffiliateKpiRecord> findTopByUserIdOrderByIdDesc(Long userId);
}