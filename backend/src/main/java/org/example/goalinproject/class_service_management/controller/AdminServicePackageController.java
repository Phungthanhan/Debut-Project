package org.example.goalinproject.class_service_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.ServicePackageRequest;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.class_service_management.service.ServicePackageService;
import org.example.goalinproject.common.constant.ServicePermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.ClassType;
import org.example.goalinproject.entity.ServiceEntity;
import org.example.goalinproject.repository.ClassTypeRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/admin/service-packages")
@RequiredArgsConstructor
public class AdminServicePackageController {
    private final ServicePackageService servicePackageService;

    @GetMapping
    @PreAuthorize("hasAuthority('" + ServicePermissions.SERVICE_PACKAGE_VIEW + "')")
    public ApiResponse<PageResponse<ServiceEntity>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, name = "class_type_id") Long classTypeId,
            @RequestParam(required = false) String priceRange,
            @RequestParam(required = false) String studentSize,
            @RequestParam(defaultValue = "createdAt,desc") String sortStr
    ) {
        return ApiResponse.<PageResponse<ServiceEntity>>builder()
                .result(servicePackageService.getAllPackages(page, size, search, classTypeId, priceRange, studentSize, sortStr))
                .build();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + ServicePermissions.SERVICE_PACKAGE_CREATE + "')")
    public ApiResponse<ServiceEntity> createService(@RequestBody ServicePackageRequest request) {
        return ApiResponse.<ServiceEntity>builder()
                .result(servicePackageService.createService(request))
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + ServicePermissions.SERVICE_PACKAGE_VIEW + "')")
    public ApiResponse<ServiceEntity> getServiceDetail(@PathVariable Long id) {
        return ApiResponse.<ServiceEntity>builder()
                .result(servicePackageService.getServiceDetail(id))
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + ServicePermissions.SERVICE_PACKAGE_UPDATE + "')")
    public ApiResponse<ServiceEntity> updateService(@PathVariable Long id, @RequestBody ServicePackageRequest request) {
        return ApiResponse.<ServiceEntity>builder()
                .result(servicePackageService.updateService(id, request))
                .build();
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAuthority('" + ServicePermissions.SERVICE_PACKAGE_ACTIVATE + "')")
    public ApiResponse<Void> activateService(@PathVariable Long id) {
        servicePackageService.activateService(id);
        return ApiResponse.<Void>builder().message("Đã kích hoạt gói dịch vụ").build();
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAuthority('" + ServicePermissions.SERVICE_PACKAGE_ACTIVATE + "')")
    public ApiResponse<Void> deactivateService(@PathVariable Long id) {
        servicePackageService.deactivateService(id);
        return ApiResponse.<Void>builder().message("Đã ngừng kích hoạt gói dịch vụ").build();
    }
}
