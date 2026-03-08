package org.example.goalinproject.coachinggroup.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coachinggroup.dto.ai.AiGroupSuggestion;
import org.example.goalinproject.coachinggroup.dto.request.*;
import org.example.goalinproject.coachinggroup.dto.response.*;
import org.example.goalinproject.coachinggroup.service.GroupCoachingAiService;
import org.example.goalinproject.coachinggroup.service.GroupCoachingService;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.interaction_feedback.enums.RefundType;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.user.service.UserService; // Import UserService
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupCoachingServiceImpl implements GroupCoachingService {

    private final ServiceEntityRepository serviceEntityRepository;

    private final GroupCoachingRequestRepository requestRepository;

    private final ClassRepository classRepository;

    private final UserService userService;

    private final RefundRequestRepository refundRequestRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final GroupCoachingAiService aiService;
    private final ObjectMapper objectMapper;
    private final GroupCoachingSessionRepository groupCoachingSessionRepository;
    private final GroupCoachingAttendanceRepository groupCoachingAttendanceRepository; // Repo mới tạo
    private final InstructorProfileRepository  instructorProfileRepository;
    private final GroupCoachingClassRepository groupCoachingClassRepository;

    private final AuditlogService auditLogService;

    @Override
    public CoachingConfigResponse getConfigMetadata() {
        CoachingConfigResponse response = new CoachingConfigResponse();

        // 1. Lấy danh sách Service đang active
        List<ServiceEntity> services = serviceEntityRepository.findAllActiveGroupCoachingServices();

        // 🔥 [QUAN TRỌNG] Định nghĩa mức phí cam kết chung tại đây (Single Source of Truth)
        // Sau này muốn đổi thành 200k hay 1tr thì sửa đúng dòng này.
        BigDecimal COMMITMENT_FEE = new BigDecimal("50000");

        // 2. Map sang DTO
        List<ConfigItemDTO> topicDTOs = services.stream()
                .map(s -> {
                    // Không cần check defaultPrice hay nhân 0.3 nữa
                    // Tất cả các chủ đề đều có mức cọc như nhau để công bằng

                    return new ConfigItemDTO(
                            s.getId(),
                            s.getName(),
                            null, // Icon (nếu có)
                            COMMITMENT_FEE // 🔥 Gán mức phí cố định
                    );
                })
                .toList();

        response.setTopics(topicDTOs);

        // ... Các phần Levels, Priorities giữ nguyên ...
        response.setLevels(Arrays.asList(
                new ConfigItemDTO("BEGINNER", "Người mới bắt đầu"),
                new ConfigItemDTO("INTERMEDIATE", "Đã có kinh nghiệm > 1 năm"),
                new ConfigItemDTO("ADVANCED", "Quản lý / Chuyên gia")
        ));

        response.setPriorities(Arrays.asList(
                new ConfigItemDTO("TIME_FIRST", "Ưu tiên khớp Lịch học"),
                new ConfigItemDTO("TOPIC_FIRST", "Ưu tiên khớp Chủ đề")
        ));

        response.setAvailabilitySlots(generateSlots());
        return response;
    }

    // ... method generateSlots giữ nguyên ...
    private List<SlotDTO> generateSlots() {
        List<SlotDTO> slots = new ArrayList<>();
        String[] dayCodes = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};
        String[] dayLabels = {"Thứ 2", "Thứ 3", "Thứ 4", "Thứ 5", "Thứ 6", "Thứ 7", "Chủ Nhật"};
        String[] sessionCodes = {"MORNING", "AFTERNOON", "EVENING"};
        String[] sessionLabels = {"Sáng", "Chiều", "Tối"};
        String[] hints = {"Khoảng 08:30 - 11:30", "Khoảng 13:30 - 17:00", "Khoảng 19:00 - 22:30"};

        for (int i = 0; i < dayCodes.length; i++) {
            for (int j = 0; j < sessionCodes.length; j++) {
                String fullCode = dayCodes[i] + "_" + sessionCodes[j];
                String fullLabel = sessionLabels[j] + " " + dayLabels[i];
                slots.add(new SlotDTO(fullCode, fullLabel, hints[j]));
            }
        }
        return slots;
    }

    // ... createRequest giữ nguyên ...
    @Override
    public SubmitResponseDTO createRequest(Long userId, SubmitRequestDTO dto) {
        if (dto.getAvailabilitySlots() == null || dto.getAvailabilitySlots().isEmpty()) {
            throw new RuntimeException("Bạn phải chọn ít nhất một khung giờ rảnh!");
        }
        GroupCoachingRequest entity = new GroupCoachingRequest();
        entity.setUserId(userId);
        entity.setServiceId(dto.getServiceId());
        entity.setTopicInterest(dto.getTopicInterest());
        entity.setPainPoints(dto.getPainPoints());
        entity.setCurrentLevel(dto.getCurrentLevel());
        entity.setPriorityFactor(dto.getPriorityFactor());
        entity.setAvailabilitySlots(dto.getAvailabilitySlots());
        entity.setStatus("PENDING_DEPOSIT");
        GroupCoachingRequest saved = requestRepository.save(entity);
        return new SubmitResponseDTO(
                saved.getId(),
                saved.getStatus(),
                "Đăng ký thành công. Vui lòng thanh toán cọc để được vào danh sách chờ."
        );
    }

    @Override
    public MyRequestStatusResponse getMyRequestStatus(Long userId) {
        // 1. Tìm yêu cầu mới nhất của User
        GroupCoachingRequest request = requestRepository.findTopByUserIdOrderByCreatedAtDesc(userId)
                .orElseThrow(() -> new RuntimeException("Bạn chưa đăng ký yêu cầu nào."));

        MyRequestStatusResponse.MyRequestStatusResponseBuilder response = MyRequestStatusResponse.builder()
                .id(request.getId())
                .status(request.getStatus())
                .topicInterest(request.getTopicInterest()) // ĐỪNG QUÊN DÒNG NÀY
                .currentLevel(request.getCurrentLevel())   // ĐỪNG QUÊN DÒNG NÀY
                .painPoints(request.getPainPoints())
                .availabilitySlots(request.getAvailabilitySlots())
                .createdAt(request.getCreatedAt());

        // --- CASE 1: ĐANG CHỜ (Chưa có lớp) ---
        if ("PENDING_DEPOSIT".equals(request.getStatus()) || "DEPOSITED_WAITING".equals(request.getStatus())
                || "CANCELLED".equals(request.getStatus())) {

            // Tính vị trí hàng chờ
            Integer position = requestRepository.countQueuePosition(request.getTopicInterest(), request.getCreatedAt());
            response.queuePosition(position != null ? position : 1);

            if ("PENDING_DEPOSIT".equals(request.getStatus())) {
                response.message("Vui lòng thanh toán cọc để bắt đầu ghép nhóm.");
            } else if ("CANCELLED".equals(request.getStatus())) {
                response.message("Yêu cầu đã bị hủy.");
            } else {
                response.message("Hệ thống đang tìm đồng đội phù hợp...");
            }
        }

        // --- CASE 2: ĐÃ CÓ LỚP (MATCHED hoặc CONFIRMED) ---
        else if ("MATCHED".equals(request.getStatus()) || "CONFIRMED".equals(request.getStatus())) {

            // A. LẤY THÔNG TIN LỚP TỪ BẢNG GROUP_COACHING_CLASSES
            if (request.getMatchedClassId() != null) {
                GroupCoachingClass matchedClass = groupCoachingClassRepository.findById(request.getMatchedClassId())
                        .orElse(null);

                if (matchedClass != null) {
                    // Logic lấy tên Giảng viên (Mentor)
                    String coachName = "Đang cập nhật";
                    if (matchedClass.getMentorId() != null) {
                        try {
                            User coach = userService.findById(matchedClass.getMentorId());
                            if (coach != null) {
                                // Ưu tiên FullName, nếu null thì lấy Email
                                coachName = (coach.getEmail() != null) ? coach.getEmail() : "Coach ID " + coach.getId();
                                // Nếu User entity của sếp có getFullName() thì dùng: coach.getFullName();
                            }
                        } catch (Exception e) {
                            log.warn("Không tìm thấy Mentor ID: {}", matchedClass.getMentorId());
                        }
                    }

                    // Map thông tin lớp vào Response
                    response.matchedClass(MatchedClassInfo.builder()
                            .classId(matchedClass.getId())
                            .name(matchedClass.getName()) // Tên lớp do AI đặt hoặc Admin sửa
                            .scheduleText(formatSlotName(matchedClass.getSelectedSlot())) // Convert MON_EVENING -> Tối Thứ 2
                            .coachName(coachName)
                            .startDate("Đang cập nhật") // Có thể lấy từ bảng Session nếu cần chi tiết
                            .build());
                }
            }

            // B. TÍNH TOÁN TIỀN NONG (DỮ LIỆU THẬT)
            ServiceEntity service = serviceEntityRepository.findById(request.getServiceId()).orElse(null);
            BigDecimal totalPrice = (service != null) ? service.getDefaultPrice() : BigDecimal.ZERO;
            BigDecimal depositAmount = (service != null && service.getRequiredDeposit() != null)
                    ? service.getRequiredDeposit()
                    : new BigDecimal("50000");
            // C. XỬ LÝ TRẠNG THÁI THANH TOÁN
            if ("MATCHED".equals(request.getStatus())) {
                // MATCHED: Tức là mới được AI ghép hoặc Admin thêm nhưng CHƯA xác nhận/chưa đóng đủ tiền
                // -> Hiện nút "Thanh toán nốt"
                response.paymentInfo(PaymentInfo.builder()
                        .status("PENDING_FULL_PAYMENT")
                        .paidAmount(depositAmount) // Giả định đã cọc
                        .remainingAmount(totalPrice.subtract(depositAmount)) // Số tiền cần đóng nốt
                        .build());

                response.message("Bạn đã được xếp lớp! Vui lòng hoàn tất học phí để vào học.");

            } else if ("CONFIRMED".equals(request.getStatus())) {
                // CONFIRMED: Admin đã duyệt hoặc Khách VIP đã đóng full
                // -> Không cần đóng thêm tiền
                response.paymentInfo(PaymentInfo.builder()
                        .status("COMPLETED")
                        .paidAmount(totalPrice)
                        .remainingAmount(BigDecimal.ZERO)
                        .build());

                response.message("Chúc mừng! Bạn đã chính thức tham gia lớp học.");
            }
        }

        return response.build();
    }

    // Helper method để hiển thị lịch học đẹp hơn
    private String formatSlotName(String slotCode) {
        if (slotCode == null) return "Chưa có lịch";
        // Map đơn giản, sếp có thể làm Map tĩnh để tối ưu
        switch (slotCode) {
            case "MON_EVENING": return "Tối Thứ 2";
            case "TUE_EVENING": return "Tối Thứ 3";
            case "WED_EVENING": return "Tối Thứ 4";
            case "THU_EVENING": return "Tối Thứ 5";
            case "FRI_EVENING": return "Tối Thứ 6";
            case "SAT_MORNING": return "Sáng Thứ 7";
            case "SUN_MORNING": return "Sáng Chủ Nhật";
            default: return slotCode;
        }
    }

    @Override
    public SubmitResponseDTO updateRequest(Long userId, Long requestId, SubmitRequestDTO dto) {
        // 1. Tìm bản ghi trong DB
        GroupCoachingRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu đăng ký với ID: " + requestId));

        // 2. Validate quyền sở hữu (User A không được sửa đơn của User B)
        if (!request.getUserId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền chỉnh sửa yêu cầu này!");
        }

        // 3. Validate trạng thái (Chỉ cho sửa khi chưa có lớp)
        // Các trạng thái bị chặn: MATCHED, CONFIRMED, COMPLETED, CANCELLED
        String currentStatus = request.getStatus();
        if ("MATCHED".equals(currentStatus) || "CONFIRMED".equals(currentStatus)) {
            throw new RuntimeException("Yêu cầu này đã được xếp lớp, không thể chỉnh sửa. Vui lòng liên hệ Admin.");
        }

        // (Optional) Nếu muốn chặn cả đơn đã huỷ
        if ("CANCELLED".equals(currentStatus)) {
            throw new RuntimeException("Yêu cầu này đã bị huỷ.");
        }

        // 4. Cập nhật thông tin mới
        // Cho phép sửa hết các thông tin sở thích, quan trọng nhất là availabilitySlots
        request.setServiceId(dto.getServiceId());
        request.setTopicInterest(dto.getTopicInterest());
        request.setPainPoints(dto.getPainPoints());
        request.setCurrentLevel(dto.getCurrentLevel());
        request.setPriorityFactor(dto.getPriorityFactor());

        // Cập nhật lịch rảnh mới
        if (dto.getAvailabilitySlots() != null && !dto.getAvailabilitySlots().isEmpty()) {
            request.setAvailabilitySlots(dto.getAvailabilitySlots());
        } else {
            throw new RuntimeException("Bạn phải chọn ít nhất một khung giờ rảnh!");
        }

        // 5. Lưu vào DB (JPA tự động update vì ID đã tồn tại)
        GroupCoachingRequest updated = requestRepository.save(request);

        return new SubmitResponseDTO(
                updated.getId(),
                updated.getStatus(),
                "Cập nhật nguyện vọng thành công."
        );
    }

    @Override
    @Transactional // Quan trọng: Đảm bảo tính toàn vẹn dữ liệu (Cancel xong phải tạo Refund)
    public SubmitResponseDTO cancelRequest(Long userId, Long requestId, CancelRequestDTO dto) {
        // 1. Tìm Request
        GroupCoachingRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu ID: " + requestId));

        // 2. Validate Quyền sở hữu
        if (!request.getUserId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền hủy yêu cầu này.");
        }

        // 3. Validate Trạng thái
        // Chỉ được hủy khi đang chờ (Chưa vào lớp)
        String status = request.getStatus();
        if ("MATCHED".equals(status) || "CONFIRMED".equals(status)) {
            throw new RuntimeException("Bạn đã được xếp lớp. Vui lòng liên hệ CSKH để được hỗ trợ hủy.");
        }
        if ("CANCELLED".equals(status)) {
            throw new RuntimeException("Yêu cầu này đã bị hủy trước đó.");
        }

        // 4. Xử lý Logic Hủy
        // Case 4.1: Đã cọc tiền -> Cần tạo yêu cầu hoàn tiền
        log.info("ID transaction: ", request.getDepositTransactionId());
        if ("DEPOSITED_WAITING".equals(status) && request.getDepositTransactionId() != null) {
            log.info("da roi vao day roi");
             PaymentTransaction tx = paymentTransactionRepository.findById(request.getDepositTransactionId()).orElseThrow(
                     () -> new RuntimeException("Không tìm thấy giao dịch")
             );BigDecimal refundAmount = tx.getAmount();

            RefundRequest refund = RefundRequest.builder()
                    .paymentTransactionId(request.getDepositTransactionId())
                    .requesterUserId(userId)
                    .reason(dto.getReason()) // Lý do từ User
                    .requestType(RefundType.CANCEL_BEFORE_CONFIRM) // Loại yêu cầu
                    .status(RefundRequest.RefundStatus.SUBMITTED) // Trạng thái mới tạo
                    .amount(refundAmount)
                    .build();

            refundRequestRepository.save(refund);
        }

        // Case 4.2: Chưa cọc (PENDING_DEPOSIT) -> Chỉ cần đổi trạng thái, không cần tạo RefundRequest

        // 5. Cập nhật trạng thái Request chính về CANCELLED
        request.setStatus("CANCELLED");
        requestRepository.save(request);

        return new SubmitResponseDTO(
                request.getId(),
                "CANCELLED",
                "Đã hủy yêu cầu thành công." + ("DEPOSITED_WAITING".equals(status) ? " Yêu cầu hoàn tiền đã được tạo." : "")
        );
    }

    @Override
    public List<AdminRequestResponse> getRequestsForAdmin(String status, String topic) {
        List<GroupCoachingRequest> requests = requestRepository.searchRequests(status, topic);

        return requests.stream().map(req -> {
            // 1. Tính số ngày chờ
            long waitingDays = 0;
            if (req.getUpdatedAt() != null) {
                waitingDays = ChronoUnit.DAYS.between(req.getUpdatedAt(), LocalDateTime.now());
            }

            // 2. Lấy thông tin User
            String userName = "Unknown";
            String email = "";
            User user = userService.findById(req.getUserId());
            if (user != null) {
                // Giả sử User entity có getFullName() hoặc sếp join bảng profiles
                userName = (user.getEmail() != null) ? user.getEmail() : "User " + user.getId();
                email = user.getEmail();
            }

            // 3. Map DTO
            return AdminRequestResponse.builder()
                    .requestId(req.getId())
                    .userId(req.getUserId())
                    .userName(userName) // Tạm dùng email làm tên nếu chưa có profile
                    .email(email)
                    .topic(req.getTopicInterest())
                    .level(req.getCurrentLevel())
                    .slots(req.getAvailabilitySlots())
                    .waitingDays(waitingDays)
                    .status(req.getStatus())
                    .build();
        }).toList();
    }

//    @Override
//    @Transactional
//    public MatchingResultResponse triggerMatching(TriggerMatchingRequest request) {
//        // 1. Lọc thô (Status & Topic)
//        List<GroupCoachingRequest> waitingPool = requestRepository.searchRequests("DEPOSITED_WAITING", request.getTargetTopic());
//        if (waitingPool.isEmpty()) return MatchingResultResponse.builder().message("Pool rỗng.").build();
//
//        int groupsCreated = 0;
//        int studentsMatched = 0;
//
//        // 2. Gom theo Level (Hard Filter) - Đảm bảo trình độ ngang nhau
//        Map<String, List<GroupCoachingRequest>> byLevel = waitingPool.stream()
//                .collect(Collectors.groupingBy(GroupCoachingRequest::getCurrentLevel));
//
//        // 3. Xử lý từng Level
//        for (List<GroupCoachingRequest> candidates : byLevel.values()) {
//
//            // Tìm Slot chung phổ biến nhất (Hard Filter Time)
//            String bestSlot = findBestCommonSlot(candidates);
//            if (bestSlot == null) continue;
//
//            // Lọc ra những người rảnh Slot đó
//            List<GroupCoachingRequest> readyForAi = candidates.stream()
//                    .filter(req -> req.getAvailabilitySlots().contains(bestSlot))
//                    .collect(Collectors.toList());
//
//            // Check Min Size
//            if (readyForAi.size() < request.getMinGroupSize()) continue;
//
//            // --- 🚀 GỌI AI ĐỂ CHIA NHÓM (SOFT FILTER) ---
//            log.info("Đang gọi AI để chia nhóm cho {} học viên level {}...", readyForAi.size(), candidates.get(0).getCurrentLevel());
//
//            // ĐÂY LÀ CHỖ DÙNG aiService
//            List<AiGroupSuggestion> aiSuggestions = aiService.analyzeAndGroupStudents(
//                    readyForAi,
//                    request.getMinGroupSize(),
//                    request.getMaxGroupSize()
//            );
//
//            // --- XỬ LÝ KẾT QUẢ AI TRẢ VỀ ---
//            if (aiSuggestions == null || aiSuggestions.isEmpty()) {
//                // FALLBACK: Nếu AI lỗi hoặc không chia được -> Gom tất cả vào 1 lớp (nếu sĩ số cho phép)
//                // Hoặc chia theo kiểu cắt lớp đơn giản (Greedy)
//                log.warn("AI không trả về kết quả hoặc lỗi. Chuyển sang chế độ Fallback (Greedy).");
//
//                // Logic Fallback đơn giản: Cứ đủ max size là cắt thành 1 lớp
//                List<GroupCoachingRequest> remaining = new ArrayList<>(readyForAi);
//                while (remaining.size() >= request.getMinGroupSize()) {
//                    int sizeToTake = Math.min(remaining.size(), request.getMaxGroupSize());
//                    List<GroupCoachingRequest> chunk = remaining.subList(0, sizeToTake);
//
//                    createClassForGroup(chunk, chunk.get(0).getTopicInterest(), bestSlot, "Lớp ghép tự động (Fallback)");
//                    groupsCreated++;
//                    studentsMatched += chunk.size();
//
//                    remaining.subList(0, sizeToTake).clear(); // Xóa những người đã ghép
//                }
//
//            } else {
//                // NORMAL: Nếu AI chia ngon lành -> Tạo lớp theo AI
//                log.info("AI đã chia thành công {} nhóm.", aiSuggestions.size());
//
//                for (AiGroupSuggestion suggestion : aiSuggestions) {
//                    List<Long> ids = suggestion.getStudentIds();
//
//                    // Map lại từ ID sang Entity
//                    List<GroupCoachingRequest> finalGroup = readyForAi.stream()
//                            .filter(r -> ids.contains(r.getId()))
//                            .collect(Collectors.toList());
//
//                    // Check lại lần cuối cho chắc (AI đôi khi hallucinate trả về ID không tồn tại trong list)
//                    if (!finalGroup.isEmpty() && finalGroup.size() >= request.getMinGroupSize()) {
//                        createClassForGroup(
//                                finalGroup,
//                                finalGroup.get(0).getTopicInterest(),
//                                bestSlot,
//                                suggestion.getGroupName() // Dùng tên AI đặt (VD: "Nhóm Tự Tin")
//                        );
//                        groupsCreated++;
//                        studentsMatched += finalGroup.size();
//                    }
//                }
//            }
//        }
//
//        return MatchingResultResponse.builder()
//                .totalGroupsCreated(groupsCreated)
//                .totalStudentsMatched(studentsMatched)
//                .message("Matching hoàn tất! Đã tạo " + groupsCreated + " nhóm.")
//                .build();
//    }
@Override
@Transactional
public MatchingResultResponse triggerMatching(TriggerMatchingRequest request) {
    // 1. Lấy danh sách học viên chờ (Pool)
    List<GroupCoachingRequest> readyForAi = requestRepository.searchRequests("DEPOSITED_WAITING", request.getTargetTopic());

    if (readyForAi.isEmpty()) return MatchingResultResponse.builder().message("Pool rỗng.").build();

    // 2. Tạo một Task ID duy nhất
    String taskId = "AI_MATCH_" + UUID.randomUUID().toString().substring(0, 8);

    // 3. Đẩy sang AI chạy ngầm (Không đợi kết quả)
    aiService.analyzeAndGroupStudentsAsync(readyForAi, request.getMinGroupSize(), request.getMaxGroupSize(), taskId);

    // 4. Trả về cho Admin ngay lập tức
    return MatchingResultResponse.builder()
            .message("Yêu cầu đã được gửi tới AI (Task ID: " + taskId + "). Hệ thống sẽ tự động tạo lớp khi có kết quả.")
            .build();
}

    // 🔥 HÀM MỚI: Xử lý khi AI trả kết quả về (Dùng cho cả Webhook gọi vào)
    @Override
    @Transactional
    public void processAiCallbackResult(List<AiGroupSuggestion> suggestions) {
        for (AiGroupSuggestion suggestion : suggestions) {
            List<GroupCoachingRequest> students = requestRepository.findAllById(suggestion.getStudentIds());
            if (!students.isEmpty()) {
                String bestSlot = findBestCommonSlot(students);
                createClassForGroup(students, students.get(0).getTopicInterest(), bestSlot, suggestion.getGroupName());
            }
        }
        log.info(">>> Đã chốt hạ thành công {} lớp từ AI Callback.", suggestions.size());
    }

    // --- HELPER METHODS ---

    private String findBestCommonSlot(List<GroupCoachingRequest> requests) {
        Map<String, Integer> slotFrequency = new HashMap<>();

        for (GroupCoachingRequest req : requests) {
            try {
                // Parse chuỗi JSON '["MON_EVENING", ...]' thành List
                List<String> slots = req.getAvailabilitySlots();
                for (String slot : slots) {
                    slotFrequency.put(slot, slotFrequency.getOrDefault(slot, 0) + 1);
                }
            } catch (Exception e) {
                // Ignore parse error
            }
        }

        // Trả về slot có tần suất xuất hiện cao nhất
        return slotFrequency.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    // Helper tạo lớp (Cập nhật thêm tham số className)
    private void createClassForGroup(List<GroupCoachingRequest> students, String topic, String slot, String className) {
        GroupCoachingClass newClass = GroupCoachingClass.builder()
                .name(className != null ? className : topic + " - " + slot) // Dùng tên AI đặt
                .topic(topic)
                .selectedSlot(slot)
                .serviceId(students.get(0).getServiceId())
                .studentCount(students.size())
                .status("PLANNING")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        GroupCoachingClass savedClass = groupCoachingClassRepository.save(newClass);

        for (GroupCoachingRequest req : students) {
            req.setStatus("MATCHED");
            req.setMatchedClassId(savedClass.getId());
            requestRepository.save(req);
        }
    }

    @Override
    public List<MatchingSuggestionResponse> getMatchingSuggestions() {
        // 1. Lấy tất cả lớp đang ở trạng thái PLANNING (Chờ duyệt)
        List<GroupCoachingClass> planningClasses = groupCoachingClassRepository.findByStatus("PLANNING");

        return planningClasses.stream().map(clazz -> {
            // 2. Lấy danh sách học viên trong lớp này
            List<GroupCoachingRequest> students = requestRepository.findByMatchedClassId(clazz.getId());

            // 3. Map thành viên
            List<MatchingSuggestionResponse.MemberSuggestion> members = students.stream().map(s -> {
                // Lấy tên User (Gọi UserService hoặc Repository)
                String userName = "Unknown";
                try {
                    User user = userService.findById(s.getUserId());
                    if (user != null) userName = (user.getEmail() != null) ? user.getEmail() : "User " + s.getUserId();
                } catch (Exception e) {}

                return MatchingSuggestionResponse.MemberSuggestion.builder()
                        .userId(s.getUserId())
                        .name(userName)
                        .painPoint(s.getPainPoints()) // Show pain point để Admin đánh giá độ hợp lý
                        .build();
            }).collect(Collectors.toList());

            ServiceEntity service = serviceEntityRepository.findById(clazz.getServiceId()).orElse(null);
            int sessions = (service != null && service.getTotalSessions() != null)
                    ? service.getTotalSessions()
                    : 8; // Fallback nếu null

            // 4. Map lớp học
            return MatchingSuggestionResponse.builder()
                    .classId(clazz.getId())
                    .groupName(clazz.getName())
                    .topic(clazz.getTopic())
                    .commonSchedule(clazz.getSelectedSlot())
                    .studentCount(clazz.getStudentCount())
                    .members(members)
                    .serviceName(service != null ? service.getName() : "")
                    .defaultSessions(sessions)
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void approveClass(ApproveClassRequest request) {
        // 1. Tìm lớp PLANNING (Do AI tạo trước đó)
        GroupCoachingClass clazz = groupCoachingClassRepository.findById(request.getAiMatchingGroupId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp chờ duyệt ID: " + request.getAiMatchingGroupId()));

        // 2. Cập nhật thông tin Lớp
        clazz.setName(request.getClassName());
        clazz.setMentorId(request.getCoachId());
        // clazz.setSchedulePattern(request.getSchedulePattern()); // Nếu Entity có trường này thì set vào
        clazz.setStatus("CONFIRMED"); // Chính thức hoạt động
        clazz.setStudentCount(request.getMemberIds().size());
        clazz.setUpdatedAt(LocalDateTime.now());

        groupCoachingClassRepository.save(clazz);

        // 3. Xử lý danh sách thành viên (Lọc member)
        // Lấy tất cả những người AI đã gợi ý vào lớp này
        List<GroupCoachingRequest> suggestedStudents = requestRepository.findByMatchedClassId(clazz.getId());

        for (GroupCoachingRequest req : suggestedStudents) {
            if (request.getMemberIds().contains(req.getUserId())) {
                // CASE A: Được Admin chọn -> CHỐT
                req.setStatus("CONFIRMED");
            } else {
                // CASE B: Bị Admin loại ra -> TRẢ VỀ POOL CHỜ
                req.setStatus("DEPOSITED_WAITING");
                req.setMatchedClassId(null); // Gỡ khỏi lớp này
            }
            requestRepository.save(req);
        }

        // 4. Lưu lịch học chi tiết (Sessions)
        if (request.getScheduleDetails() != null) {
            int sessionNum = 1;
            for (ApproveClassRequest.SessionDetail detail : request.getScheduleDetails()) {
                GroupCoachingSession session = GroupCoachingSession.builder()
                        .classId(clazz.getId())
                        .sessionNumber(sessionNum++)
                        .startTime(detail.getStartTime())
                        .endTime(detail.getEndTime())
                        .status("SCHEDULED")
                        .build();
                groupCoachingSessionRepository.save(session);
            }
        }

        log.info("Đã duyệt lớp {} với {} học viên.", clazz.getName(), clazz.getStudentCount());
    }

    @Override
    @Transactional
    public void rejectSuggestion(RejectSuggestionRequest request) {
        Long classId = request.getTempGroupId();

        // 1. Tìm lớp đang chờ (PLANNING)
        GroupCoachingClass clazz = groupCoachingClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhóm gợi ý ID: " + classId));

        // Chỉ được reject lớp đang Planning, lớp đã Confirm thì không được xóa bừa
        if (!"PLANNING".equals(clazz.getStatus())) {
            throw new RuntimeException("Chỉ có thể từ chối các nhóm đang ở trạng thái Gợi ý (PLANNING).");
        }

        // 2. Ghi log lý do (Quan trọng để tracking)
        log.info("Admin từ chối nhóm AI [ID={} - {}]. Lý do: {}",
                classId, clazz.getName(), request.getReason());

        // 3. Giải phóng học viên (Thả về hồ Waiting)
        List<GroupCoachingRequest> students = requestRepository.findByMatchedClassId(classId);
        for (GroupCoachingRequest req : students) {
            req.setStatus("DEPOSITED_WAITING"); // Quay lại trạng thái chờ
            req.setMatchedClassId(null);        // Gỡ liên kết lớp
            requestRepository.save(req);
        }

        // 4. Xóa lớp nháp
        // Sếp có thể chọn: Xóa vĩnh viễn (delete) HOẶC đổi status sang REJECTED để lưu lịch sử.
        // Ở đây tôi chọn DELETE cho sạch DB vì lớp này chưa từng diễn ra.
        groupCoachingClassRepository.delete(clazz);

        log.info("Đã giải phóng {} học viên và xóa nhóm gợi ý.", students.size());
    }

    @Override
    @Transactional
    public void addMemberToClass(Long classId, AddMemberRequest request) {
        // 1. Tìm Lớp
        GroupCoachingClass clazz = groupCoachingClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học ID: " + classId));

        // Validate: Chỉ được thêm vào lớp Đang chờ, Đã chốt hoặc Đang chạy
        // Không được thêm vào lớp Đã kết thúc hoặc Đã hủy
        if ("COMPLETED".equals(clazz.getStatus()) || "CANCELLED".equals(clazz.getStatus())) {
            throw new RuntimeException("Không thể thêm thành viên vào lớp đã kết thúc hoặc bị hủy.");
        }

        // 2. Tìm hoặc Tạo Request cho User
        GroupCoachingRequest userRequest = requestRepository.findTopByUserIdOrderByCreatedAtDesc(request.getUserId())
                .orElse(null);

        if (userRequest == null) {
            // CASE A: User mới tinh -> Tạo Request giả lập
            userRequest = new GroupCoachingRequest();
            userRequest.setUserId(request.getUserId());
            userRequest.setCreatedAt(LocalDateTime.now());
            userRequest.setServiceId(clazz.getServiceId());
            userRequest.setTopicInterest(clazz.getTopic());
            userRequest.setCurrentLevel("UNKNOWN");
            userRequest.setPainPoints("Được Admin thêm thủ công");

            // Fix lỗi Type Mismatch (String -> List)
            userRequest.setAvailabilitySlots(Collections.singletonList(clazz.getSelectedSlot()));
        } else {
            // CASE B: User cũ -> Validate xem có đang học lớp nào khác không
            if ("CONFIRMED".equals(userRequest.getStatus())) {
                throw new RuntimeException("Học viên này đang học một lớp khác rồi!");
            }
            // Nếu đang MATCHED ở lớp khác thì cho phép ghi đè (ưu tiên lệnh của Admin)
        }

        // 3. XỬ LÝ THANH TOÁN & TRẠNG THÁI (CORE LOGIC)
        userRequest.setMatchedClassId(clazz.getId());
        userRequest.setUpdatedAt(LocalDateTime.now());

        if ("FULL_PAID".equalsIgnoreCase(request.getPaymentStatus())) {
            // TRƯỜNG HỢP 1: Đã đóng tiền (Admin xác nhận)
            userRequest.setStatus("CONFIRMED"); // -> Vào học luôn

            // Tăng sĩ số lớp ngay lập tức
            clazz.setStudentCount(clazz.getStudentCount() + 1);
            groupCoachingClassRepository.save(clazz);

            log.info("Admin thêm User {} vào lớp {} (Đã thanh toán)", request.getUserId(), clazz.getName());

        } else {
            // TRƯỜNG HỢP 2: Chưa đóng tiền (Chỉ giữ chỗ / Pending Payment)
            userRequest.setStatus("MATCHED"); // -> Chỉ mới được ghép lớp, chưa được học

            // Lưu ý: CHƯA tăng sĩ số vội, hoặc Tăng sĩ số (tùy sếp).
            // Thường là chưa tăng, bao giờ đóng tiền mới tăng để tránh chiếm slot ảo.
            // Ở đây tôi giữ nguyên sĩ số, khi nào User thanh toán thành công thì mới +1.

            log.info("Admin thêm User {} vào lớp {} (Chờ thanh toán)", request.getUserId(), clazz.getName());
        }

        requestRepository.save(userRequest);
    }

    @Override
    @Transactional
    public void removeMemberFromClass(Long classId, Long userId, RemoveMemberRequest request, Long adminId) {

        // 1. Tìm Lớp
        GroupCoachingClass clazz = groupCoachingClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp ID: " + classId));

        // 🔥 CHECK LOGIC 1: CHẶN XÓA KHI LỚP ĐANG/ĐÃ HỌC
        if ("IN_PROGRESS".equals(clazz.getStatus()) || "COMPLETED".equals(clazz.getStatus())) {
            throw new RuntimeException("Lớp đang diễn ra hoặc đã kết thúc. Không thể xóa thành viên lúc này!");
        }

        // 2. Tìm Request
        GroupCoachingRequest userRequest = requestRepository.findByMatchedClassId(classId).stream()
                .filter(r -> r.getUserId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Học viên ID " + userId + " không có trong lớp này."));

        // Snapshot data cũ để ghi Audit
        Map<String, Object> oldDataSnapshot = new HashMap<>();
        oldDataSnapshot.put("status", userRequest.getStatus());
        oldDataSnapshot.put("matchedClassId", userRequest.getMatchedClassId());

        // 3. Cập nhật trạng thái Request -> CANCELLED
        userRequest.setStatus("CANCELLED");
        userRequest.setMatchedClassId(null);
        userRequest.setUpdatedAt(LocalDateTime.now());
        requestRepository.save(userRequest);

        // Ghi Audit Log: XÓA
        auditLogService.logAction(adminId, "REMOVE_MEMBER_FROM_CLASS", "GroupCoachingRequest",
                userRequest.getId(), oldDataSnapshot, "CANCELLED");

        // 4. Giảm sĩ số
        if (clazz.getStudentCount() > 0) {
            clazz.setStudentCount(clazz.getStudentCount() - 1);
            groupCoachingClassRepository.save(clazz);
        }

        // 🔥 CHECK LOGIC 2: TỰ ĐỘNG LẤY SỐ TIỀN GỐC ĐỂ HOÀN
        if ("REFUND".equalsIgnoreCase(request.getAction())) {
            if (userRequest.getDepositTransactionId() == null) {
                log.warn("User {} chưa đóng tiền, không có gì để hoàn.", userId);
                return;
            }

            // Tìm giao dịch gốc để lấy số tiền chuẩn xác
            PaymentTransaction originalTxn = paymentTransactionRepository.findById(userRequest.getDepositTransactionId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch gốc ID: " + userRequest.getDepositTransactionId()));

            BigDecimal amountToRefund = originalTxn.getAmount(); // Lấy đúng số tiền họ đã đóng

            String fullReason = request.getReason() + " [Thực hiện bởi Admin ID: " + adminId + "]";

            RefundRequest refund = RefundRequest.builder()
                    .paymentTransactionId(originalTxn.getId())
                    .requesterUserId(userId)
                    .amount(amountToRefund) // <--- Dùng tiền từ DB, không dùng từ Request
                    .reason(fullReason)
                    .status(RefundRequest.RefundStatus.SUBMITTED)
                    .requestType(RefundType.ADMIN_FORCE_REMOVE)
                    .build();

            refundRequestRepository.save(refund);

            // Ghi Audit Log: HOÀN TIỀN
            auditLogService.logAction(adminId, "CREATE_ADMIN_REFUND", "RefundRequest",
                    refund.getId(), null, refund);

            log.info("Admin {} đã xóa User {} và tạo lệnh hoàn tiền: {}", adminId, userId, amountToRefund);
        }
    }

    @Override
    public List<CoachClassResponse> getMyClassesForCoach(Long coachId) {
        // 1. Định nghĩa thế nào là "ACTIVE"
        // Lấy cả CONFIRMED (Sắp dạy), IN_PROGRESS (Đang dạy) và COMPLETED (Lịch sử)
        List<String> activeStatuses = Arrays.asList("CONFIRMED", "IN_PROGRESS", "COMPLETED");

        // 2. Query DB
        List<GroupCoachingClass> classes = groupCoachingClassRepository
                .findByMentorIdAndStatusInOrderByUpdatedAtDesc(coachId, activeStatuses);

        // 3. Map sang DTO
        return classes.stream().map(c -> CoachClassResponse.builder()
                        .classId(c.getId())
                        .className(c.getName())
                        .topic(c.getTopic())
                        .scheduleText(formatSlotName(c.getSelectedSlot())) // Tái sử dụng hàm format "MON_EVENING" -> "Tối Thứ 2"
                        .studentCount(c.getStudentCount())
                        .status(c.getStatus())
                        .updatedAt(c.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<SessionParticipantResponse> getClassParticipants(Long classId, Long scheduleId, Long coachId) {
        // 1. Validate Coach (Có phải lớp của ông này không?)
        GroupCoachingClass clazz = groupCoachingClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp không tồn tại"));

        if (!clazz.getMentorId().equals(coachId)) {
            throw new RuntimeException("Bạn không có quyền xem danh sách lớp này.");
        }

        // 2. Lấy danh sách học viên trong lớp
        List<GroupCoachingRequest> requests = requestRepository.findByMatchedClassId(classId);

        // 3. Lấy tổng số buổi học của lớp này (Cố định cho cả danh sách)
        long totalSessions = groupCoachingSessionRepository.countByClassId(classId);

        // 4. Map sang DTO
        return requests.stream().map(req -> {
            Long studentId = req.getUserId();

            // --- 🔄 LOGIC ĐIỂM DANH THẬT ---
            // Đếm số buổi học viên này thực sự có mặt (PRESENT)
            long presentCount = groupCoachingAttendanceRepository.countPresentSessions(classId, studentId);
            String statsObj = presentCount + "/" + totalSessions;

            // --- 📝 LẤY NOTE ĐIỂM DANH MỚI NHẤT (Nếu có) ---
            // Lấy note của học viên này trong buổi học hiện tại (scheduleId)
            String attendanceNote = groupCoachingAttendanceRepository
                    .findBySessionIdAndStudentId(scheduleId, studentId)
                    .map(GroupCoachingAttendance::getNote)
                    .orElse("Chưa có ghi chú buổi học.");

            // Lấy thông tin User
            User student = userService.findById(studentId);
            String fullName = (student != null && student.getFullName() != null) ? student.getFullName() : "Học viên " + studentId;
            String avatar = (student != null && student.getAvatar() != null) ? student.getAvatar() : "default-avatar.png";

            // Xử lý Profile & Phone an toàn
            String phone = "N/A";
            if (student != null && student.getStudentProfile() != null) {
                phone = student.getStudentProfile().getPhone();
            }

            // Masking Phone
            String maskedPhone = phone;
            if (phone != null && phone.length() > 4 && !"N/A".equals(phone)) {
                maskedPhone = phone.substring(0, 4) + "***";
            }

            // Xử lý Payment Stage
            String paymentStage = "UNKNOWN";
            if ("CONFIRMED".equals(req.getStatus())) paymentStage = "FULL_PAID";
            else if ("MATCHED".equals(req.getStatus())) paymentStage = "DEPOSIT_ONLY";

            return SessionParticipantResponse.builder()
                    .studentId(studentId)
                    .fullName(fullName)
                    .avatar(avatar)
                    .phone(maskedPhone)
                    .paymentStage(paymentStage)
                    .insightData(SessionParticipantResponse.InsightData.builder()
                            .painPoint(req.getPainPoints())
                            .topicInterest(req.getTopicInterest())
                            .currentLevel(req.getCurrentLevel())
                            .build())
                    .attendanceStats(statsObj) // <--- Số liệu thật: Ví dụ "1/4" thay vì "2/4" máy móc
                    .note(attendanceNote)      // <--- Hiển thị note Coach vừa ghi lúc điểm danh
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void submitAttendance(Long classId, Long sessionId, Long coachId, SubmitAttendanceRequest request) {
        // 1. Validate Lớp Học (Class)
        GroupCoachingClass clazz = groupCoachingClassRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại ID: " + classId));

        // 2. Security Check: Chỉ Giảng viên của lớp (hoặc Admin) mới được điểm danh
        if (!clazz.getMentorId().equals(coachId)) {
            // Nếu có logic Admin thì check thêm Role ở đây, hiện tại chặn cứng
            throw new RuntimeException("Bạn không có quyền điểm danh lớp này (Không phải Mentor phụ trách).");
        }

        // 3. Validate Buổi Học (Session)
        GroupCoachingSession session = groupCoachingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Buổi học không tồn tại ID: " + sessionId));

        // Kiểm tra xem Session này có đúng thuộc về Class này không (Tránh hack ID)
        if (!session.getClassId().equals(classId)) {
            throw new RuntimeException("Buổi học ID " + sessionId + " không thuộc lớp ID " + classId);
        }

        // 4. Xử lý danh sách điểm danh (Upsert Logic)
        for (SubmitAttendanceRequest.AttendanceItem item : request.getAttendances()) {

            // Tìm xem đã điểm danh chưa
            GroupCoachingAttendance attendance = groupCoachingAttendanceRepository
                    .findBySessionIdAndStudentId(sessionId, item.getStudentId())
                    .orElse(null);

            if (attendance == null) {
                // CASE A: Chưa có -> TẠO MỚI (INSERT)
                attendance = GroupCoachingAttendance.builder()
                        .sessionId(sessionId)
                        .studentId(item.getStudentId())
                        .status(item.getStatus())
                        .note(item.getNote())
                        .build();
            } else {
                // CASE B: Có rồi -> CẬP NHẬT (UPDATE)
                attendance.setStatus(item.getStatus());
                attendance.setNote(item.getNote());
                // Hibernate tự cập nhật cột updatedAt nhờ @PreUpdate
            }

            // Lưu xuống DB
            groupCoachingAttendanceRepository.save(attendance);
        }

        log.info("Coach ID {} đã điểm danh thành công cho Session {} - Class {}", coachId, sessionId, classId);
    }

    @Override
    @Transactional
    public CronJobResponse processDailyJobs() {
        log.info(">>> ĐANG CHẠY CRON JOB HÀNG NGÀY: Quét hoàn tiền & Nhắc phí...");

        int cancelledCount = 0;
        int remindedCount = 0;
        LocalDateTime now = LocalDateTime.now();

        // --- NHIỆM VỤ 1: QUÉT REQUEST QUÁ HẠN 14 NGÀY (CANCEL & REFUND) ---
        // Tìm các đơn PENDING_DEPOSIT hoặc DEPOSITED_WAITING tạo > 14 ngày trước
        LocalDateTime threshold14Days = now.minusDays(14);
        List<GroupCoachingRequest> overdueRequests = requestRepository
                .findOverdueRequests(threshold14Days, Arrays.asList("PENDING_DEPOSIT", "DEPOSITED_WAITING"));

        for (GroupCoachingRequest req : overdueRequests) {
            // Nếu đã đóng cọc (DEPOSITED_WAITING) -> Tạo lệnh hoàn tiền tự động
            if ("DEPOSITED_WAITING".equals(req.getStatus()) && req.getDepositTransactionId() != null) {
                createAutoRefund(req, "Hệ thống tự động hủy do quá hạn 14 ngày chưa ghép được lớp.");
            }

            req.setStatus("CANCELLED");
            req.setUpdatedAt(now);
            requestRepository.save(req);
            cancelledCount++;
        }

        // --- NHIỆM VỤ 2: NHẮC PHÍ HỌC VIÊN ĐÃ CÓ LỚP (MATCHED > 24H) ---
        // Tìm các đơn MATCHED mà lần cập nhật cuối (lúc vào lớp) > 24 giờ trước
        LocalDateTime threshold24Hours = now.minusHours(24);
        List<GroupCoachingRequest> pendingPaymentRequests = requestRepository
                .findPendingPaymentMatched(threshold24Hours);

        for (GroupCoachingRequest req : pendingPaymentRequests) {
            sendPaymentReminderNotification(req.getUserId(), req.getMatchedClassId());
            remindedCount++;
        }

        return CronJobResponse.builder()
                .cancelledRequests(cancelledCount)
                .remindersSent(remindedCount)
                .executedAt(now)
                .build();
    }

// --- HELPER METHODS ---

    private void createAutoRefund(GroupCoachingRequest req, String reason) {
        PaymentTransaction tx = paymentTransactionRepository.findById(req.getDepositTransactionId()).orElse(null);
        if (tx != null) {
            RefundRequest refund = RefundRequest.builder()
                    .paymentTransactionId(tx.getId())
                    .requesterUserId(req.getUserId())
                    .amount(tx.getAmount())
                    .reason(reason)
                    .status(RefundRequest.RefundStatus.SUBMITTED)
                    .requestType(RefundType.SYSTEM_AUTO_CANCEL)
                    .build();
            refundRequestRepository.save(refund);
            log.info(">>> [CRON] Đã tạo hoàn tiền cho User ID: {}", req.getUserId());
        }
    }

    private void sendPaymentReminderNotification(Long userId, Long classId) {
        // Giả sử sếp đã có NotificationService, nếu chưa thì log tạm
        log.info(">>> [CRON] Gửi Noti nhắc đóng tiền cho User: {} - Lớp: {}", userId, classId);
        // Code gửi Noti thực tế ở đây...
    }

    @Override
    public MyClassResponse getMyClassDetails(Long userId) {
        // 1. Tìm Request đã CONFIRMED của User
        GroupCoachingRequest request = requestRepository.findTopByUserIdOrderByCreatedAtDesc(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin đăng ký."));

        if (!"CONFIRMED".equals(request.getStatus())) {
            throw new RuntimeException("Bạn chưa chính thức tham gia lớp học nào (Status: " + request.getStatus() + ")");
        }

        // 2. Lấy thông tin Lớp
        GroupCoachingClass clazz = groupCoachingClassRepository.findById(request.getMatchedClassId())
                .orElseThrow(() -> new RuntimeException("Lớp học không tồn tại."));

        // 3. Lấy tên Mentor
        String mentorName = "Đang cập nhật";
        if (clazz.getMentorId() != null) {
            User mentor = userService.findById(clazz.getMentorId());
            if (mentor != null) mentorName = mentor.getFullName() != null ? mentor.getFullName() : mentor.getEmail();
        }

        // 4. Lấy danh sách Sessions
        List<GroupCoachingSession> sessions = groupCoachingSessionRepository.findByClassIdOrderBySessionNumberAsc(clazz.getId());

        // Tính tiến độ
        int total = sessions.size();
        int finished = (int) sessions.stream().filter(s -> "COMPLETED".equals(s.getStatus())).count();

        // 5. Map sang DTO
        List<MyClassResponse.SessionDTO> sessionDTOs = sessions.stream().map(s ->
                MyClassResponse.SessionDTO.builder()
                        .id(s.getId())
                        .sessionNumber(s.getSessionNumber())
                        .startTime(s.getStartTime())
                        .endTime(s.getEndTime())
                        .status(s.getStatus())
                        // Giả lập link Zoom (Trong thực tế sếp lưu trong DB)
                        .zoomLink("https://zoom.us/j/123456789?pwd=HocVienVip")
                        .documentUrl(s.getStatus().equals("COMPLETED") ? "https://drive.google.com/..." : null)
                        .recordingUrl(s.getStatus().equals("COMPLETED") ? "https://youtube.com/..." : null)
                        .build()
        ).toList();

        return MyClassResponse.builder()
                .classId(clazz.getId())
                .className(clazz.getName())
                .topic(clazz.getTopic())
                .mentorName(mentorName)
                .totalSessions(total)
                .finishedSessions(finished)
                .sessions(sessionDTOs)
                .build();
    }

    @Override
    public List<InstructorQuickInfoDTO> searchInstructors(String keyword) {
        return instructorProfileRepository.searchInstructors(keyword).stream()
                .map(p -> InstructorQuickInfoDTO.builder()
                        .userId(p.getUser().getId()) // Lấy User ID làm khóa chính
                        .fullName(p.getFullName())
                        .email(p.getUser().getEmail())
                        .avatar(p.getAvatar())
                        .expertise(p.getExpertise())
                        .build())
                .toList();
    }
}