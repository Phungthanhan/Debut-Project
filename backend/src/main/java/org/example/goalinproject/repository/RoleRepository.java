package org.example.goalinproject.repository;

import org.example.goalinproject.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
    @Query("SELECT p.code FROM User u JOIN u.roles r JOIN r.permissions p WHERE u.id = :userId")
    List<String> findPermissionsStringByUserId(@Param("userId") Long userId);
}
