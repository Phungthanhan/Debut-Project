package org.example.goalinproject.admin.controller;

import org.example.goalinproject.admin.dto.request.InvitationCreateRequest;
import org.example.goalinproject.email.service.InvitationService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.UserInvitation;
import org.example.goalinproject.repository.UserInvitationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/staff-invitations")
public class AdminInvitationController {
    @Autowired
    private InvitationService invitationService;
    @Autowired
    private UserInvitationRepository invitationRepository;

    // Lấy danh sách (Bạn tự implement phần get list nhé, dùng JPA findAll đơn giản)
    @GetMapping
    public ResponseEntity<?> getAll() {
        List<UserInvitation> list = invitationRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.<List<UserInvitation>>builder()
                .code(1000)
                .result(list)
                .build());
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody InvitationCreateRequest request) {
        Long currentUserId = 1L; // Mock ID
        return ResponseEntity.ok(invitationService.createInvitation(request, currentUserId));
    }

    @PostMapping("/{id}/resend")
    public ResponseEntity<?> resend(@PathVariable Long id) {
        invitationService.resendInvitation(id);
        return ResponseEntity.ok("Đã gửi lại lời mời thành công");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        invitationService.deleteInvitation(id);
        return ResponseEntity.ok("Đã xóa lời mời");
    }
}
