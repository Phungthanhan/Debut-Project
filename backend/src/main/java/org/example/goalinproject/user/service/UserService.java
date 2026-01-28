package org.example.goalinproject.user.service;

import org.example.goalinproject.entity.User;
import org.example.goalinproject.user.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    /**
     * Lấy thông tin chi tiết của người dùng hiện tại đang đăng nhập
     * @return UserResponse chứa thông tin cá nhân và profile tương ứng (Student/Instructor)
     */
    UserResponse getMyInfo(User user);

    List<User> findAllById(List<Long> userIds);

    User findById(Long id);

    User findByEmail(String email);

    Boolean existsById(Long id);

    List<Long> findUserIdsByEmailContaining(String keyword);
}
