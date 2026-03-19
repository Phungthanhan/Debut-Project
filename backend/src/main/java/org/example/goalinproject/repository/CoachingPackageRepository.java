package org.example.goalinproject.repository;

import org.example.goalinproject.entity.CoachingPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoachingPackageRepository extends JpaRepository<CoachingPackage, Long> {
    // Chỉ lấy ra các gói đang mở bán (is_active = true)
    List<CoachingPackage> findByIsActiveTrue();
}
