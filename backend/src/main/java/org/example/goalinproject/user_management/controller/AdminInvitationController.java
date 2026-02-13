package org.example.goalinproject.user_management.controller;

import org.example.goalinproject.common.constant.UserManagementPermissions;
import org.example.goalinproject.user_management.dto.request.InvitationCreateRequest;
import org.example.goalinproject.user_management.service.InvitationService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.UserInvitation;
import org.example.goalinproject.repository.UserInvitationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/admin/staff-invitations")
public class AdminInvitationController {
    @Autowired
    private InvitationService invitationService;
    @Autowired
    private UserInvitationRepository invitationRepository;
    @GetMapping
    @PreAuthorize("hasAuthority('" + UserManagementPermissions.USER_VIEW + "')")
    public ResponseEntity<?> getAll() {
        List<UserInvitation> list = invitationRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.<List<UserInvitation>>builder()
                .code(1000)
                .result(list)
                .build());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('" + UserManagementPermissions.USER_CREATE + "')")
    public ResponseEntity<?> create(@RequestBody InvitationCreateRequest request) {
        Long currentUserId = 1L;
        return ResponseEntity.ok(invitationService.createInvitation(request, currentUserId));
    }

    @PostMapping("/{id}/resend")
    @PreAuthorize("hasAuthority('" + UserManagementPermissions.USER_CREATE + "')")
    public ResponseEntity<?> resend(@PathVariable Long id) {
        invitationService.resendInvitation(id);
        return ResponseEntity.ok("Đã gửi lại lời mời thành công");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('" + UserManagementPermissions.USER_DELETE + "')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        invitationService.deleteInvitation(id);
        return ResponseEntity.ok("Đã xóa lời mời");
    }
}
