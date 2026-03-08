package org.example.goalinproject.coachinggroup.controller;

import org.example.goalinproject.coachinggroup.dto.request.CancelRequestDTO;
import org.example.goalinproject.coachinggroup.dto.request.SubmitRequestDTO;
import org.example.goalinproject.coachinggroup.dto.response.CoachingConfigResponse;
import org.example.goalinproject.coachinggroup.dto.response.MyClassResponse;
import org.example.goalinproject.coachinggroup.dto.response.MyRequestStatusResponse;
import org.example.goalinproject.coachinggroup.dto.response.SubmitResponseDTO;
import org.example.goalinproject.coachinggroup.service.GroupCoachingService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse; // 🔥 Import class ApiResponse chung của dự án
import org.example.goalinproject.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/group-coaching")
public class GroupCoachingController {

    @Autowired
    private GroupCoachingService groupCoachingService;

    // 1. Lấy Config
    @GetMapping("/config")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CoachingConfigResponse>> getConfig() {
        CoachingConfigResponse config = groupCoachingService.getConfigMetadata();

        ApiResponse<CoachingConfigResponse> response = new ApiResponse<>();
        response.setResult(config);

        return ResponseEntity.ok(response);
    }

    // 2. Gửi yêu cầu
    @PostMapping("/requests")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SubmitResponseDTO>> submitRequest(
            @CurrentUser User user,
            @RequestBody SubmitRequestDTO requestDTO) {

        SubmitResponseDTO result = groupCoachingService.createRequest(user.getId(), requestDTO);

        ApiResponse<SubmitResponseDTO> response = new ApiResponse<>();
        response.setResult(result);

        return ResponseEntity.ok(response);
    }

    // 3. Xem trạng thái
    @GetMapping("/requests/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<MyRequestStatusResponse>> getMyStatus(@CurrentUser User user) {
        MyRequestStatusResponse status = groupCoachingService.getMyRequestStatus(user.getId());

        ApiResponse<MyRequestStatusResponse> response = new ApiResponse<>();
        response.setResult(status);

        return ResponseEntity.ok(response);
    }

    // 4. Cập nhật yêu cầu
    @PutMapping("/requests/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SubmitResponseDTO>> updateRequest(
            @CurrentUser User user,
            @PathVariable("id") Long requestId,
            @RequestBody SubmitRequestDTO requestDTO) {

        SubmitResponseDTO result = groupCoachingService.updateRequest(user.getId(), requestId, requestDTO);

        ApiResponse<SubmitResponseDTO> response = new ApiResponse<>();
        response.setResult(result);

        return ResponseEntity.ok(response);
    }

    // 5. Hủy yêu cầu
    @PostMapping("/requests/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<SubmitResponseDTO>> cancelRequest(
            @CurrentUser User user,
            @PathVariable("id") Long requestId,
            @RequestBody CancelRequestDTO cancelDTO) {

        SubmitResponseDTO result = groupCoachingService.cancelRequest(user.getId(), requestId, cancelDTO);

        ApiResponse<SubmitResponseDTO> response = new ApiResponse<>();
        response.setResult(result);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-class")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<MyClassResponse> getMyClass(@CurrentUser User user) {
        return ApiResponse.<MyClassResponse>builder()
                .result(groupCoachingService.getMyClassDetails(user.getId()))
                .build();
    }
}