package org.example.goalinproject.email.controller;

import org.example.goalinproject.admin.dto.request.AcceptInvitationRequest;
import org.example.goalinproject.email.dto.request.AcceptInvitationGoogleRequest;
import org.example.goalinproject.email.service.InvitationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/invitations")
public class PublicInvitationController {
    @Autowired
    private InvitationService invitationService;

    @GetMapping("/validate")
    public ResponseEntity<?> validate(@RequestParam String token) {
        try {
            var invite = invitationService.validateToken(token);
            return ResponseEntity.ok(Map.of(
                    "email", invite.getEmail(),
                    "role", invite.getInvitedRole().getName(),
                    "valid", true
            ));
        } catch (Exception e) {
            // [THÊM DÒNG NÀY] Để in lỗi chi tiết ra cửa sổ Run của IntelliJ
            e.printStackTrace();
            System.out.println(">>> LỖI VALIDATE: " + e.getMessage());

            return ResponseEntity.badRequest().body(Map.of("valid", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/accept-google")
    public ResponseEntity<?> acceptGoogle(@RequestBody AcceptInvitationGoogleRequest request) {
        invitationService.acceptInvitationWithGoogle(request);
        return ResponseEntity.ok("Tài khoản đã được tạo thành công qua Google!");
    }
}
