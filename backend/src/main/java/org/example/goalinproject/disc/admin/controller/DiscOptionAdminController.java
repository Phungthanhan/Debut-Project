package org.example.goalinproject.disc.admin.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.DiscPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.dto.request.UpdateDiscOptionRequest;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/disc/options")
@RequiredArgsConstructor
@Tag(name = "Admin - DISC Options", description = "Quản lý đáp án chi tiết")
public class DiscOptionAdminController {

    private final DiscTestService discTestService;

    @PutMapping("/{optionId}")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Void> updateOption(
            @PathVariable Long optionId,
            @RequestBody @Valid UpdateDiscOptionRequest request) {

        discTestService.updateOption(optionId, request);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật option thành công")
                .build();
    }

    @DeleteMapping("/{optionId}")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEMPLATE_UPDATE + "')")
    public ApiResponse<Void> deleteOption(@PathVariable Long optionId) {

        discTestService.deleteOption(optionId);

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã xóa option")
                .build();
    }
}
