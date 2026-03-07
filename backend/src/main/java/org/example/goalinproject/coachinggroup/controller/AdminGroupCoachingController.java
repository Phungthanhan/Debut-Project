        package org.example.goalinproject.coachinggroup.controller;

        import lombok.RequiredArgsConstructor;
        import org.example.goalinproject.coachinggroup.dto.request.*;
        import org.example.goalinproject.coachinggroup.dto.response.AdminRequestResponse;
        import org.example.goalinproject.coachinggroup.dto.response.InstructorQuickInfoDTO;
        import org.example.goalinproject.coachinggroup.dto.response.MatchingResultResponse;
        import org.example.goalinproject.coachinggroup.dto.response.MatchingSuggestionResponse;
        import org.example.goalinproject.coachinggroup.service.GroupCoachingService;
        import org.example.goalinproject.common.annotation.CurrentUser;
        import org.example.goalinproject.common.constant.GroupCoachingPermissions; // Import Constant
        import org.example.goalinproject.common.response.ApiResponse;
        import org.example.goalinproject.entity.User;
        import org.springframework.http.ResponseEntity;
        import org.springframework.security.access.prepost.PreAuthorize;
        import org.springframework.web.bind.annotation.*;

        import java.util.List;

        @RestController
        @RequestMapping("/admin/group-coaching")
        @RequiredArgsConstructor
        public class AdminGroupCoachingController {

            private final GroupCoachingService groupCoachingService;

            // 8. Xem danh sách chờ (Waiting Pool)
            @GetMapping("/requests")
            // 👇 CHECK QUYỀN THEO PERMISSION (Chuẩn chỉ)
            @PreAuthorize("hasAuthority('" + GroupCoachingPermissions.GROUP_COACHING_REQUEST_VIEW + "')")
            public ResponseEntity<List<AdminRequestResponse>> getWaitingRequests(
                    @RequestParam(value = "status", required = false) String status,
                    @RequestParam(value = "topic", required = false) String topic) {

                List<AdminRequestResponse> result = groupCoachingService.getRequestsForAdmin(status, topic);
                return ResponseEntity.ok(result);
            }

            @PostMapping("/matching/trigger")
            @PreAuthorize("hasAuthority('" + GroupCoachingPermissions.GROUP_COACHING_MATCH_CREATE + "')")
            public ResponseEntity<MatchingResultResponse> triggerMatching(
                    @RequestBody TriggerMatchingRequest request) {

                MatchingResultResponse result = groupCoachingService.triggerMatching(request);
                return ResponseEntity.ok(result);
            }

            @GetMapping("/matching/suggestions") // Bỏ jobId vì mình làm realtime, không cần job queue phức tạp
            @PreAuthorize("hasAuthority('" + GroupCoachingPermissions.GROUP_COACHING_MATCH_CREATE + "')")
            public ResponseEntity<List<MatchingSuggestionResponse>> getSuggestions() {

                List<MatchingSuggestionResponse> suggestions = groupCoachingService.getMatchingSuggestions();

                if (suggestions.isEmpty()) {
                    return ResponseEntity.noContent().build();
                }
                return ResponseEntity.ok(suggestions);
            }

            @PostMapping("/classes")
            @PreAuthorize("hasAuthority('" + GroupCoachingPermissions.GROUP_COACHING_MATCH_CONFIRM + "')")
            public ResponseEntity<ApiResponse<String>> approveClass(@RequestBody ApproveClassRequest request) {

                groupCoachingService.approveClass(request);

                return ResponseEntity.ok(ApiResponse.success("Duyệt lớp thành công! Lịch học đã được tạo."));
            }

            @PostMapping("/matching/reject")
            @PreAuthorize("hasAuthority('" + GroupCoachingPermissions.GROUP_COACHING_MATCH_CREATE + "')")
            public ResponseEntity<ApiResponse<String>> rejectSuggestion(@RequestBody RejectSuggestionRequest request) {

                groupCoachingService.rejectSuggestion(request);

                return ResponseEntity.ok(ApiResponse.success("Đã từ chối nhóm gợi ý. Các học viên đã quay lại hàng chờ."));
            }

            // 13. Thêm thành viên thủ công (Manual Add)
            @PostMapping("/classes/{classId}/members")
            // Dùng đúng quyền CLASS_UPDATE vừa tạo
            @PreAuthorize("hasAuthority('" + GroupCoachingPermissions.GROUP_COACHING_CLASS_UPDATE + "')")
            public ResponseEntity<ApiResponse<String>> addMemberToClass(
                    @PathVariable Long classId,
                    @RequestBody AddMemberRequest request) {

                groupCoachingService.addMemberToClass(classId, request);

                return ResponseEntity.ok(ApiResponse.success("Đã thêm học viên vào lớp thành công!"));
            }

            @DeleteMapping("/classes/{classId}/members/{userId}")
            @PreAuthorize("hasAuthority('" + GroupCoachingPermissions.GROUP_COACHING_CLASS_UPDATE + "')")
            public ResponseEntity<ApiResponse<String>> removeMember(
                    @PathVariable Long classId,
                    @PathVariable Long userId,
                    @RequestBody RemoveMemberRequest request,
                    @CurrentUser User admin) { // <--- Lấy info Admin tại đây

                // Truyền ID Admin xuống service để lưu log
                groupCoachingService.removeMemberFromClass(classId, userId, request, admin.getId());

                return ResponseEntity.ok(ApiResponse.success("Đã xóa học viên khỏi lớp" +
                        ("REFUND".equals(request.getAction()) ? " và tạo lệnh hoàn tiền." : ".")));
            }

            @GetMapping("/instructors/search")
            @PreAuthorize("hasAuthority('" + GroupCoachingPermissions.GROUP_COACHING_MATCH_CONFIRM + "')")
            public ResponseEntity<List<InstructorQuickInfoDTO>> searchInstructors(
                    @RequestParam("q") String keyword) {
                return ResponseEntity.ok(groupCoachingService.searchInstructors(keyword));
            }


        }
