package org.example.goalinproject.system_governance.repository;

import org.example.goalinproject.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SARoleRepository extends JpaRepository<Role, Long> {
    // SỬA: Đổi từ findByCode -> findByName để đúng với field 'name' trong Entity và API SA-002
    Optional<Role> findByName(String name);
}