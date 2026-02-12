package org.example.goalinproject.disc.admin.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.DiscPermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.admin.service.DiscTestService;
import org.example.goalinproject.disc.test.dto.response.DiscTemplateResponse;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/disc")
@RequiredArgsConstructor
public class DiscInternalTestController {
    private final DiscTestService discTestService;

    @GetMapping("/templates/internal")
    @PreAuthorize("hasAuthority('" + DiscPermissions.DISC_TEST_INTERNAL_ACCESS + "')")
    public ApiResponse<List<DiscTemplateResponse>> getInternalTemplates(@CurrentUser User user) {
        // Lưu ý: Có thể check thêm role User ở đây nếu muốn bảo mật kỹ hơn
        // Ví dụ: if (!user.getRole().equals("EMPLOYEE")) throw ...

        List<DiscTemplateResponse> result = discTestService.getInternalTemplates();

        return ApiResponse.<List<DiscTemplateResponse>>builder()
                .code(1000)
                .message("Lấy danh sách bài test nội bộ thành công")
                .result(result)
                .build();
    }
}
