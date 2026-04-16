package org.example.goalinproject.affiliate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.affiliate.dto.request.AffiliateRankRequest;
import org.example.goalinproject.affiliate.dto.response.AffiliateRankIdResponse;
import org.example.goalinproject.affiliate.dto.response.AffiliateRankResponse;
import org.example.goalinproject.affiliate.service.AffiliateConfigService;
import org.example.goalinproject.common.constant.AffiliatePermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/affiliate-ranks")
@RequiredArgsConstructor
public class AffiliateRankAdminController {

    private final AffiliateConfigService configService;

    // API 1.9: Danh sách cấu hình Cấp bậc
    @GetMapping
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.AFFILIATE_RANK_VIEW + "')")
    public ApiResponse<List<AffiliateRankResponse>> getAllRanks() {
        return ApiResponse.<List<AffiliateRankResponse>>builder()
                .code(1000)
                .message("Success")
                .result(configService.getAllRanks())
                .build();
    }

    // API 1.10: Thêm/Sửa Cấp bậc
    @PostMapping
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.AFFILIATE_RANK_UPDATE + "')")
    public ApiResponse<AffiliateRankIdResponse> saveRank(@Valid @RequestBody AffiliateRankRequest request) {
        return ApiResponse.<AffiliateRankIdResponse>builder()
                .code(1000)
                .message("Success")
                .result(configService.saveRank(request))
                .build();
    }
}
