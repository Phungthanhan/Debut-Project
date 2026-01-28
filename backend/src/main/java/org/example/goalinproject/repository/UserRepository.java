package org.example.goalinproject.repository;

import org.example.goalinproject.entity.User;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> { // Long chứ không phải String

    // Tìm user bằng email để đăng nhập
    Optional<User> findByEmail(String email);

    // Kiểm tra email đã tồn tại chưa (lúc đăng ký)
    boolean existsByEmail(String email);

    List<UserResponse> findAllById(Long id);

    // Tìm ID của user có email chứa keyword
    @Query("SELECT u.id FROM User u WHERE LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Long> findUserIdsByEmailContaining(@Param("keyword") String keyword);
}
