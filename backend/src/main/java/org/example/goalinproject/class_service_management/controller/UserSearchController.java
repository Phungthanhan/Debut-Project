package org.example.goalinproject.class_service_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.response.StudentDTO;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class UserSearchController {

    private final UserRepository userRepository;

    // API: /admin/users/search?q=...
    @GetMapping("/search")
    public ResponseEntity<ApiResponse> searchUsers(@RequestParam(value = "q", required = false) String query) {
        List<StudentDTO> students;

        // Nếu không có từ khóa -> Lấy tất cả
        if (query == null || query.trim().isEmpty()) {
            students = userRepository.findAllStudentDTOs();
        } else {
            // Có từ khóa -> Tìm trong cả Email và Tên Profile
            students = userRepository.searchStudentsOnly(query);
        }

        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Tìm thấy " + students.size() + " học viên.")
                .result(students) // Trả về List<StudentDTO> chuẩn form
                .build());
    }
}
