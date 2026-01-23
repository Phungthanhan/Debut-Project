package org.example.goalinproject.repository;

import org.example.goalinproject.entity.User;
import org.example.goalinproject.user.dto.response.UserResponse;
import org.springframework.data.jpa.repository.JpaRepository;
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
}
