package org.example.goalinproject.enrollment.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.enrollment.service.impl.ClassServiceImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/classes")
@RequiredArgsConstructor
public class ClassController {

    private final ClassServiceImpl classService;

    // API-043: Lấy thông tin vào lớp
    @GetMapping("/{id}/join-info")
    public ResponseEntity<?> getJoinInfo(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Lấy thông tin vào lớp thành công")
                .result(classService.getJoinInfo(id))
                .build());
    }
}