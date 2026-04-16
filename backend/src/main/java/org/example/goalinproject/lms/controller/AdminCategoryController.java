package org.example.goalinproject.lms.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.AffiliateQuizCategory;
import org.example.goalinproject.repository.AffiliateQuizCategoryRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/lms/categories")
@RequiredArgsConstructor
public class AdminCategoryController {
    private final AffiliateQuizCategoryRepository categoryRepository;

    @GetMapping
    public ApiResponse<List<AffiliateQuizCategory>> getAll() {
        return ApiResponse.<List<AffiliateQuizCategory>>builder()
                .code(1000)
                .message("Lấy danh mục thành công")
                .result(categoryRepository.findAll())
                .build();
    }

    @PostMapping
    public ApiResponse<AffiliateQuizCategory> create(@RequestBody AffiliateQuizCategory cat) {
        return ApiResponse.<AffiliateQuizCategory>builder()
                .code(1000).result(categoryRepository.save(cat)).build();
    }

    @PutMapping("/{id}")
    public ApiResponse<AffiliateQuizCategory> update(@PathVariable Long id, @RequestBody AffiliateQuizCategory cat) {
        // Tìm record cũ trong DB
        AffiliateQuizCategory existingCat = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));

        existingCat.setName(cat.getName());
        existingCat.setDescription(cat.getDescription());

        // Lưu lại
        return ApiResponse.<AffiliateQuizCategory>builder()
                .code(1000)
                .message("Cập nhật danh mục thành công")
                .result(categoryRepository.save(existingCat))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Long id) {
        categoryRepository.deleteById(id);
        return ApiResponse.<String>builder().code(1000).result("Đã xóa danh mục").build();
    }
}
