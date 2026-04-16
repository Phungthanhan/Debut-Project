package org.example.goalinproject.class_service_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.CreateSubstituteRequest;
import org.example.goalinproject.class_service_management.service.SubstituteService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.SubstituteRequest;
import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.repository.SubstituteInvitationRepository;
import org.example.goalinproject.repository.InstructorProfileRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/substitute")
@RequiredArgsConstructor
public class SubstituteController {

    private final SubstituteService substituteService;
    private final SubstituteInvitationRepository invitationRepository;
    private final InstructorProfileRepository instructorRepository; // 🔥 Thêm repo này để tra cứu

    // 1. Admin tạo yêu cầu tìm người dạy thay (Broadcast)
    @PostMapping("/request")
    public ResponseEntity<?> createRequest(@RequestBody CreateSubstituteRequest request) {
        SubstituteRequest result = substituteService.createAndBroadcastRequest(request);
        return ResponseEntity.ok(new ApiResponse<>(1000, "Đã gửi lời mời dạy thay thành công!", result));
    }

    // 2. Giảng viên bấm nút "Chấp nhận" (Accept)
    // 🔥 ĐỔI THAM SỐ THÀNH userId
    @PostMapping("/accept")
    public ResponseEntity<?> acceptRequest(
            @RequestParam Long requestId,
            @RequestParam Long userId) {

        try {
            // Truyền thẳng userId xuống Service, Service sẽ tự phiên dịch
            substituteService.acceptRequest(requestId, userId);
            return ResponseEntity.ok(new ApiResponse<>(1000, "Chúc mừng! Bạn đã nhận lớp thành công.", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(9999, e.getMessage(), null));
        }
    }

    // 3. API cho Giảng viên xem danh sách thư mời của mình
    // 🔥 ĐỔI THAM SỐ THÀNH userId
    @GetMapping("/my-invitations")
    public ResponseEntity<?> getMyInvitations(@RequestParam Long userId) {
        // 🔥 LOGIC PHIÊN DỊCH: Từ User ID -> Instructor ID
        InstructorProfile instructor = instructorRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Tài khoản này không phải là giảng viên"));

        return ResponseEntity.ok(new ApiResponse<>(1000, "Lấy danh sách thành công", invitationRepository.getMyInvitations(instructor.getId())));
    }
}