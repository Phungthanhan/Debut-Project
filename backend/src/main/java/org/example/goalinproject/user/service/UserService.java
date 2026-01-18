package org.example.goalinproject.user.service;

import org.example.goalinproject.entity.User;
import org.example.goalinproject.user.dto.response.UserResponse;

public interface UserService {
    /**
     * Lấy thông tin chi tiết của người dùng hiện tại đang đăng nhập
     * @return UserResponse chứa thông tin cá nhân và profile tương ứng (Student/Instructor)
     */
    UserResponse getMyInfo(User user);
}
