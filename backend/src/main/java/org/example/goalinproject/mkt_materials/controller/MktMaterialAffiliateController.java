package org.example.goalinproject.mkt_materials.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.MktMaterialsPermission;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.mkt_materials.dto.response.MktMaterialResponse;
import org.example.goalinproject.mkt_materials.service.MktMaterialService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/affiliates/mkt-materials")
@RequiredArgsConstructor
public class MktMaterialAffiliateController {

    private final MktMaterialService mktMaterialService;

    @GetMapping
    @PreAuthorize("hasAuthority('" + MktMaterialsPermission.MKT_MATERIAL_VIEW + "')")
    public ApiResponse<Page<MktMaterialResponse>> getMaterials(Pageable pageable) {
        return ApiResponse.success(mktMaterialService.getMaterialsForAffiliate(pageable));
    }
    @GetMapping("/{id}/details")
    public ApiResponse<MktMaterialResponse> getDetails(@PathVariable Long id) {
        return ApiResponse.success(mktMaterialService.getById(id));
    }
}