package org.example.goalinproject.profiles_roles.controller;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.profiles_roles.dto.request.StudentProfileUpdateRequest;
import org.example.goalinproject.profiles_roles.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/student") // Khớp với request.put('/users/profile') của frontend
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentProfilesController {
    private final StudentService studentService; // Service xử lý logic lưu DB

    @PutMapping("/profile")
    public ResponseEntity<?> updateStudentProfile(
            @RequestBody StudentProfileUpdateRequest request,
            @CurrentUser User currentUser
    ) {
        // Gọi Service để lưu dữ liệu vào bảng Users và StudentProfiles
        studentService.updateStudentProfile(currentUser.getId(), request);

        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Cập nhật hồ sơ thành công")
                .build());
    }
    // Thêm hàm này vào StudentProfilesController.java
    @GetMapping("/profile")
    public ResponseEntity<?> getStudentProfile(@CurrentUser User currentUser) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Thành công")
                .result(studentService.getStudentProfile(currentUser.getId()))
                .build());
    }
}
