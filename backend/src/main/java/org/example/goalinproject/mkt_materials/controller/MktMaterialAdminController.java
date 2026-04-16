package org.example.goalinproject.mkt_materials.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.MktMaterialsPermission;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.mkt_materials.dto.request.CreateMktMaterialRequest;
import org.example.goalinproject.mkt_materials.dto.response.MktMaterialResponse;
import org.example.goalinproject.mkt_materials.service.MktMaterialService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin/mkt-materials")
@RequiredArgsConstructor
public class MktMaterialAdminController {

    private final MktMaterialService mktMaterialService;

    @PostMapping(consumes = {"multipart/form-data"})
    @PreAuthorize("hasAuthority('" + MktMaterialsPermission.MKT_MATERIAL_MANAGE + "')")
    public ApiResponse<MktMaterialResponse> create(
            @CurrentUser User user,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @Valid @RequestPart("data") CreateMktMaterialRequest request) {
        Long currentUserId = user.getId();

        return ApiResponse.success(mktMaterialService.createMaterial(request, file, currentUserId));
    }
    @GetMapping
    @PreAuthorize("hasAuthority('" + MktMaterialsPermission.MKT_MATERIAL_MANAGE + "')")
    public ApiResponse<Page<MktMaterialResponse>> getList(
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ApiResponse.success(mktMaterialService.getMaterialsForAdmin(search, pageable));
    }

    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasAuthority('" + MktMaterialsPermission.MKT_MATERIAL_MANAGE + "')")
    public ApiResponse<String> toggleStatus(@PathVariable Long id) {
        mktMaterialService.toggleStatus(id);
        return ApiResponse.success("Đã cập nhật trạng thái");
    }
    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    @PreAuthorize("hasAuthority('" + MktMaterialsPermission.MKT_MATERIAL_MANAGE + "')")
    public ApiResponse<MktMaterialResponse> update(
            @PathVariable Long id,
            @RequestPart(value = "file", required = false) MultipartFile file,
            @Valid @RequestPart("data") CreateMktMaterialRequest request) {

        // Cần đảm bảo mktMaterialService của bạn có hàm updateMaterial
        return ApiResponse.success(mktMaterialService.updateMaterial(id, request, file));
    }

    // THÊM MỚI: API Xóa tài nguyên
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + MktMaterialsPermission.MKT_MATERIAL_MANAGE + "')")
    public ApiResponse<String> delete(@PathVariable Long id) {
        mktMaterialService.deleteMaterial(id);
        return ApiResponse.success("Đã xóa tài nguyên thành công");
    }
}