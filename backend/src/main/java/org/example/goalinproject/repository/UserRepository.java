package org.example.goalinproject.repository;

import org.example.goalinproject.entity.User;

import org.example.goalinproject.user.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // 1. Tìm user bằng email (Dùng cho login/security)
    Optional<User> findByEmail(String email);

    // 2. Kiểm tra email đã tồn tại chưa (Dùng cho register/validation)
    boolean existsByEmail(String email);

    // 3. Đếm số lượng user theo Role và Status (Dùng cho logic nghiệp vụ Admin)
    // Lưu ý: Query này yêu cầu Entity User phải có quan hệ @ManyToMany hoặc @OneToMany với roles,
    // và role phải có thuộc tính 'name'.
    @Query("SELECT COUNT(u) FROM User u JOIN u.roles r WHERE r.name = :roleName AND u.status = :status")
    long countByRoleNameAndStatus(@Param("roleName") String roleName, @Param("status") UserStatus status);
}