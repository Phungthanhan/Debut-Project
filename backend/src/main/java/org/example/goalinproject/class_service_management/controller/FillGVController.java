package org.example.goalinproject.class_service_management.controller;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
// 👇 Đổi tên class ở đây
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class FillGVController {
    private final UserRepository userRepository;

    // API: Lấy danh sách Giảng viên
    @GetMapping("/instructors")
    public ResponseEntity<ApiResponse> getInstructors() {
        // ... (Code cũ giữ nguyên)
        // Lưu ý: Sửa lại đoạn Map.of như bài trước mình chỉ để tránh lỗi ép kiểu
        List<User> instructors = userRepository.findAllInstructors();

        List<Map<String, Object>> result = instructors.stream().map(u -> Map.<String, Object>of(
                "id", u.getId(),
                "fullName", u.getFullName(),
                "email", u.getEmail()
        )).toList();

        return ResponseEntity.ok(ApiResponse.builder()
                .message("Lấy danh sách giảng viên thành công")
                .result(result)
                .build());
    }
}
