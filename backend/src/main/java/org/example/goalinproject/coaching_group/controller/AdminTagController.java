package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.CreateTagRequest;
import org.example.goalinproject.coaching_group.dto.response.TagResponse;
import org.example.goalinproject.coaching_group.service.TagManagementService;
import org.example.goalinproject.common.constant.CoachingGroupPermissions; // Import Permission
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize; // Import Security
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/tags")
@RequiredArgsConstructor
public class AdminTagController {

    private final TagManagementService tagManagementService;

    // API 4.1: CMS Tạo Tag mới
    @PostMapping
    // Kiểm tra quyền: Phải có quyền "COACHING_TAG_CREATE" mới được gọi API này
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_TAG_CREATE + "')")
    public ApiResponse<TagResponse> createTag(@RequestBody CreateTagRequest request) {

        TagResponse response = tagManagementService.createTag(request);

        return ApiResponse.<TagResponse>builder()
                .code(1000)
                .message("Tạo Tag thành công")
                .result(response)
                .build();
    }

    // API 4.1.2: Lấy danh sách Tag
    @GetMapping
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_TAG_CREATE + "')")
    public ApiResponse<List<TagResponse>> getAllTags() {
        List<TagResponse> response = tagManagementService.getAllTags();
        return ApiResponse.<List<TagResponse>>builder()
                .code(1000)
                .message("Success")
                .result(response)
                .build();
    }

    // API 4.1.3: CMS Xóa Tag
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_TAG_CREATE + "')")
    public ApiResponse<Boolean> deleteTag(@PathVariable("id") Long id) {

        Boolean result = tagManagementService.deleteTag(id);

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Xóa Thẻ thành công")
                .result(result)
                .build();
    }
}