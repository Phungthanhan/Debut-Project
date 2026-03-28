package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateRank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AffiliateRankRepository extends JpaRepository<AffiliateRank, Long> {
}
