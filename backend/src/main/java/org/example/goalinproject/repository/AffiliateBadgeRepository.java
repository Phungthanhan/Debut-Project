package org.example.goalinproject.repository;

import org.example.goalinproject.entity.AffiliateBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AffiliateBadgeRepository extends JpaRepository<AffiliateBadge, Integer> {
}