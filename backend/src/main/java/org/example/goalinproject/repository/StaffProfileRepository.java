package org.example.goalinproject.repository;

import org.example.goalinproject.entity.StaffProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StaffProfileRepository extends JpaRepository<StaffProfile, Long>{
    Optional<StaffProfile> findByUserId(Long userId);
}
