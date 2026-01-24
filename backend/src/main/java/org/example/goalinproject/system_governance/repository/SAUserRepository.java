package org.example.goalinproject.system_governance.repository;

import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SAUserRepository extends JpaRepository<User, Long> {
    // Tìm Admin (những user có role không phải STUDENT/INSTRUCTOR - logic giả định) (SA-010)
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r.name NOT IN ('STUDENT', 'INSTRUCTOR') " +
            "AND (:search IS NULL OR lower(u.email) LIKE lower(concat('%', :search, '%')))")
    Page<User> findAdmins(String search, Pageable pageable);

    // 2. Đếm số lượng user có role cụ thể (Dùng để chặn xóa Super Admin cuối cùng)
    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = :roleName")
    long countByRoleName(@Param("roleName") String roleName);
}