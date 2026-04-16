package org.example.goalinproject.class_service_management.controller;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.ClassType;
import org.example.goalinproject.repository.ClassTypeRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/class-types")
@RequiredArgsConstructor
public class AdminClassTypeController {
    private final ClassTypeRepository classTypeRepository;

    @GetMapping
    public ApiResponse<List<ClassType>> getAllClassTypes() {
        return ApiResponse.<List<ClassType>>builder()
                .result(classTypeRepository.findAll())
                .build();
    }
}
