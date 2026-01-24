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

    // ✅ FIX LỖI "could not determine data type":
    // Bổ sung CAST(:search AS text) vào ngay chỗ kiểm tra IS NULL.
    // Giờ đây dù truyền NULL, Postgres vẫn hiểu đó là "Một cái Text đang bị Null", chứ không ngáo ngơ nữa.
    @Query(value = "SELECT DISTINCT u.* FROM users u " +
            "INNER JOIN user_roles ur ON u.id = ur.user_id " +
            "INNER JOIN roles r ON ur.role_id = r.id " +
            "WHERE r.name NOT IN ('STUDENT', 'INSTRUCTOR') " +
            "AND (CAST(:search AS text) IS NULL OR u.email ILIKE CONCAT('%', CAST(:search AS text), '%')) " +
            "ORDER BY u.id DESC",
            countQuery = "SELECT COUNT(DISTINCT u.id) FROM users u " +
                    "INNER JOIN user_roles ur ON u.id = ur.user_id " +
                    "INNER JOIN roles r ON ur.role_id = r.id " +
                    "WHERE r.name NOT IN ('STUDENT', 'INSTRUCTOR') " +
                    "AND (CAST(:search AS text) IS NULL OR u.email ILIKE CONCAT('%', CAST(:search AS text), '%'))",
            nativeQuery = true)
    Page<User> findAdmins(@Param("search") String search, Pageable pageable);

    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = :roleName")
    long countByRoleName(@Param("roleName") String roleName);
}