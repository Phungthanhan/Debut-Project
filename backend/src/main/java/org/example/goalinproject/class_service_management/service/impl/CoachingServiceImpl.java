package org.example.goalinproject.class_service_management.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.class_service_management.dto.request.CoachingCreateRequest;
import org.example.goalinproject.class_service_management.dto.request.CoachingScheduleRequest;
import org.example.goalinproject.class_service_management.dto.request.MeetingInfoRequest;
import org.example.goalinproject.class_service_management.dto.request.PayCoachingRequest;
import org.example.goalinproject.class_service_management.dto.response.CoachingResponse;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.class_service_management.enums.ECoachingStatus;
import org.example.goalinproject.class_service_management.enums.EOperatorStatus;
import org.example.goalinproject.class_service_management.service.CoachingService;
import org.example.goalinproject.class_service_management.service.ScheduleValidationService;
import org.example.goalinproject.coaching_group.service.WalletService;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.common.gg_meet.GoogleMeetService;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.common.payment.vnpay.service.VnPayService;
import org.example.goalinproject.disc.test.dto.response.PaymentTransactionResponse;
import org.example.goalinproject.enrollment.dto.response.MyCoachingResponse;
import org.example.goalinproject.enrollment.dto.response.MyCoachingSlotResponse;
import org.example.goalinproject.enrollment.dto.response.VnPayIpnResponse;
import org.example.goalinproject.enrollment.enums.TransactionType;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.enrollment.enums.RefundType;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.user.enums.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value; // Nhớ import cái này nhé

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CoachingServiceImpl implements CoachingService {
    private final ScheduleValidationService scheduleValidator;
    private final CoachingSessionRepository coachingRepo;
    private final UserRepository userRepo;
    private final PaymentTransactionRepository paymentRepo;
    private final StudentProfileRepository studentProfileRepo;
    private final CoachingSlotRepository coachingSlotRepo;
    private final NotificationFacadeService notificationFacadeService;
    private final GoogleMeetService googleMeetService;
    private final InstructorProfileRepository instructorProfileRepo;
    private final WalletService walletService;
    private final VnPayService vnPayService;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }

    private boolean isAdmin(User user) {
        if (user.getRoles() == null || user.getRoles().isEmpty()) return false;

        return user.getRoles().stream()
                .anyMatch(role -> {
                    String name = role.getName();
                    return "SUPER_ADMIN".equals(name) ||
                            "OFFICE_ADMIN".equals(name);
                });
    }

    private CoachingSession getSessionEntity(Long id) {
        return coachingRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Session not found with id: " + id));
    }

    @Override
    public PageResponse<CoachingResponse> getAllSessions(
            int page, int size, String search, String statusStr, String priceRange, List<String> dateRange,
            Long studentIdFilter, Long instructorIdFilter, Long operatorIdFilter, String sortStr
    ) {
        // 🌟 2. XỬ LÝ LOGIC SORTING TỪ VUE.JS GỬI LÊN
        String sortBy = "createdAt";
        Sort.Direction sortDirection = Sort.Direction.DESC;

        if (sortStr != null && sortStr.contains(",")) {
            String[] sortParams = sortStr.split(",");
            sortBy = sortParams[0];
            if (sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc")) {
                sortDirection = Sort.Direction.ASC;
            }
        }

        int validPage = (page < 1) ? 1 : page;
        int validSize = (size < 1) ? 5 : size;
        // Tạo PageRequest với Sort động
        PageRequest pageable = PageRequest.of(validPage - 1, validSize, Sort.by(sortDirection, sortBy));

        if (search != null && !search.trim().isEmpty()) {
            search = "%" + search.trim().toLowerCase() + "%";
        } else {
            search = "%%"; // 🌟 QUAN TRỌNG: "%%" trong SQL có nghĩa là lấy TẤT CẢ
        }

        // 2. Status (Vẫn giữ nguyên dùng null và Enum như đã sửa ở bước trước)
        ECoachingStatus finalStatus = null;
        if (statusStr != null && !statusStr.trim().isEmpty()) {
            try {
                finalStatus = ECoachingStatus.valueOf(statusStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Trạng thái không hợp lệ để lọc: " + statusStr);
            }
        }


        // 3. Price Logic (Giữ nguyên của bạn)
        Double minPrice = null;
        Double maxPrice = null;
        if (priceRange != null) {
            switch (priceRange) {
                case "free":
                    minPrice = 0.0;
                    maxPrice = 0.0;
                    break;
                case "under_500k":
                    maxPrice = 500000.0;
                    break;
                case "500k_2m":
                    minPrice = 500000.0;
                    maxPrice = 2000000.0;
                    break;
                case "over_2m":
                    minPrice = 2000000.0;
                    break;
            }
        }

        // 4. Date Logic
        LocalDateTime startDate = null;
        LocalDateTime endDate = null;
        if (dateRange != null && dateRange.size() == 2) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            startDate = LocalDate.parse(dateRange.get(0), formatter).atStartOfDay();
            endDate = LocalDate.parse(dateRange.get(1), formatter).atTime(LocalTime.MAX);
        }

        User currentUser = getCurrentUser();

        // 🌟 3. XỬ LÝ LỌC INSTRUCTOR (Gộp logic phân quyền và bộ lọc)
        if (!isAdmin(currentUser)) {
            // Nếu không phải Admin, ép buộc chỉ xem lớp của chính mình
            instructorIdFilter = currentUser.getId();
        }

        // 🌟 4. TRUYỀN TẤT CẢ BIẾN XUỐNG REPOSITORY
        Page<CoachingSession> pageData = coachingRepo.findWithFilters(
                search, finalStatus, minPrice, maxPrice, startDate, endDate,
                studentIdFilter, instructorIdFilter, operatorIdFilter, pageable
        );

        // Convert List<Entity> -> List<DTO>
        List<CoachingResponse> dtoList = pageData.getContent().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return PageResponse.<CoachingResponse>builder()
                .content(dtoList)
                .pageNo(page)
                .pageSize(size)
                .totalElements(pageData.getTotalElements())
                .totalPages(pageData.getTotalPages())
                .build();
    }

    @Override
    public CoachingResponse createSession(CoachingCreateRequest req) {
        User currentUser = getCurrentUser();
        Long instructorIdToSave = req.getInstructorId();

        if (req.getOperatorId() != null) {
            User op = userRepo.findById(req.getOperatorId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy người phụ trách"));

            // Kiểm tra role hệ thống
            boolean isValidOp = op.getRoles().stream().anyMatch(Role::getIsSystemRole);
            if (!isValidOp) {
                throw new RuntimeException("Người được chọn không hợp lệ để làm Trợ giảng!");
            }
        }
        // 1. Khởi tạo thông tin Lớp học
        CoachingSession session = CoachingSession.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .studentId(req.getStudentId())
                .instructorId(instructorIdToSave)
                .operatorId(req.getOperatorId())
                .operatorStatus(req.getOperatorId() != null ? EOperatorStatus.PENDING : null)
                .feedbackFormId(req.getFeedbackFormId())
                .createdBy(currentUser.getId())
                .status(ECoachingStatus.DRAFT)
                .isPaid(false)
                .classTypeId(req.getClassTypeId())
                .createdAt(LocalDateTime.now())
                .build();

        // 2. LƯU XUỐNG DB TRƯỚC (Để lấy được ID của Session)
        CoachingSession savedSession = coachingRepo.save(session);

        try {
            log.info("🌟 BẮT ĐẦU VÀO LUỒNG GỬI THÔNG BÁO CHO LỚP: {}", req.getTitle());

            // Xử lý chuỗi mô tả để tránh bị null hoặc rỗng
            String descriptionText = (req.getDescription() != null && !req.getDescription().trim().isEmpty())
                    ? req.getDescription()
                    : "Không có ghi chú thêm.";

            // 1. THÔNG BÁO CHO HỌC VIÊN
            User student = userRepo.findById(req.getStudentId()).orElse(null);
            if (student != null) {
                log.info("✅ Đã tìm thấy Học viên: {}, tiến hành gửi email...", student.getEmail());
                String targetUrl = frontendUrl + "/enrollment/my-learning";

                // 🌟 CHUẨN PAYLOAD: Dùng ClassStatusPayload
                NotificationPayloads.ClassStatusPayload payload = new NotificationPayloads.ClassStatusPayload(
                        student.getFullName(),
                        "Coaching 1-1: " + req.getTitle(), // 🔥 THÊM TIỀN TỐ CHO ĐẸP
                        descriptionText, // Đưa phần ghi chú vào statusMessage
                        targetUrl
                );

                notificationFacadeService.sendNotification(
                        student.getId(),
                        "🎉 Thông báo lớp Coaching mới: " + req.getTitle(),
                        "Bạn vừa được xếp vào lớp Coaching 1:1 với vai trò Học viên.",
                        targetUrl,
                        NotificationType.COACHING_11_STATUS_UPDATE, // ✅ ĐÃ ĐỔI SANG ENUM MỚI
                        NotificationChannel.WEB_AND_EMAIL,
                        payload
                );
            } else {
                log.warn("❌ CẢNH BÁO: Không tìm thấy Học viên với ID = {}", req.getStudentId());
            }

            // 2. THÔNG BÁO CHO GIẢNG VIÊN
            User instructor = userRepo.findById(instructorIdToSave).orElse(null);
            if (instructor != null) {
                log.info("✅ Đã tìm thấy Giảng viên: {}, tiến hành gửi email...", instructor.getEmail());
                String targetUrl = frontendUrl + "/instructor/coaching";

                // 🌟 CHUẨN PAYLOAD: Dùng ClassAssignmentPayload
                NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                        instructor.getFullName(),
                        "Giảng viên",
                        "Coaching 1-1: " + req.getTitle(),
                        descriptionText,
                        targetUrl
                );

                notificationFacadeService.sendNotification(
                        instructor.getId(),
                        "🎉 Thông báo phân công Coaching: " + req.getTitle(),
                        "Bạn vừa được phân công phụ trách lớp Coaching 1:1 với vai trò Giảng viên.",
                        targetUrl,
                        NotificationType.COACHING_11_INSTRUCTOR_ASSIGNED, // ✅ ĐÃ ĐỔI SANG ENUM MỚI
                        NotificationChannel.WEB_AND_EMAIL,
                        payload
                );
            } else {
                log.warn("❌ CẢNH BÁO: Không tìm thấy Giảng viên với ID = {}", instructorIdToSave);
            }

            // 3. THÔNG BÁO CHO TRỢ GIẢNG (Nếu có)
            if (req.getOperatorId() != null) {
                User operator = userRepo.findById(req.getOperatorId()).orElse(null);
                if (operator != null) {
                    log.info("✅ Đã tìm thấy Trợ giảng: {}, tiến hành gửi email...", operator.getEmail());
                    String targetUrl = frontendUrl + "/operator/coaching-confirm?sessionId=" + savedSession.getId();

                    // 🌟 CHUẨN PAYLOAD: Dùng ClassAssignmentPayload
                    NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                            operator.getFullName(),
                            "Trợ giảng",
                            "Coaching 1-1: " + req.getTitle(),
                            "Vui lòng xác nhận hỗ trợ lớp Coaching. Ghi chú: " + descriptionText,
                            targetUrl
                    );

                    notificationFacadeService.sendNotification(
                            operator.getId(),
                            "🎧 Yêu cầu hỗ trợ lớp Coaching: " + req.getTitle(),
                            "Bạn vừa được chỉ định làm Trợ giảng. Vui lòng xác nhận.",
                            targetUrl,
                            NotificationType.COACHING_11_OPERATOR_INVITE, // ✅ ĐÃ ĐỔI SANG ENUM MỚI
                            NotificationChannel.WEB_AND_EMAIL,
                            payload
                    );
                } else {
                    log.warn("❌ CẢNH BÁO: Không tìm thấy Trợ giảng với ID = {}", req.getOperatorId());
                }
            }

            log.info("🌟 ĐÃ HOÀN TẤT LUỒNG GỬI THÔNG BÁO!");

        } catch (Exception e) {
            log.error("❌ Lỗi nghiêm trọng khi gửi thông báo lớp Coaching: {}", req.getTitle(), e);
        }

        // 4. TRẢ VỀ KẾT QUẢ
        return convertToResponse(savedSession);
    }

    @Override
    @Transactional
    public void cancelSession(Long id, String reason) {
        CoachingSession session = getSessionEntity(id);
        User currentUser = getCurrentUser();

        if (!isAdmin(currentUser) && !session.getInstructorId().equals(currentUser.getId())) {
            throw new RuntimeException("Bạn không có quyền hủy lớp này");
        }

        if (Boolean.TRUE.equals(session.getIsPaid())) {
            List<CoachingSlot> slots = coachingSlotRepo.findBySessionIdOrderByStartTimeAsc(id);

            LocalDateTime actualStartTime = slots.isEmpty() ? session.getStartTime() : slots.get(0).getStartTime();

            if (actualStartTime != null) {
                LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                long minutesUntilStart = ChronoUnit.MINUTES.between(now, actualStartTime);

                if (minutesUntilStart < 30) {
                    throw new RuntimeException("Đã thanh toán: Chỉ có thể hủy trước giờ học thực tế ít nhất 30 phút!");
                }
            }

            log.info(">>> Session {} đã thanh toán. Đang tự động hoàn tiền vào ví...", id);

            BigDecimal refundAmount = BigDecimal.valueOf(session.getCost());
            String refundNote = "Hoàn tiền do hủy lớp Coaching 1:1: " + session.getTitle() + ". Lý do: " + reason;
            Long studentUserId = session.getStudentId(); // Ở CoachingSession, studentId lưu User ID

            if (studentUserId != null && refundAmount.compareTo(BigDecimal.ZERO) > 0) {

                // 1. Cộng tiền thẳng vào ví
                walletService.refundToWallet(studentUserId, refundAmount, refundNote, id);

                // 2. Tạo Biên lai Hoàn tiền (PaymentTransaction)
                var studentProfile = studentProfileRepo.findByUserId(studentUserId).orElse(null);
                Long profileId = studentProfile != null ? studentProfile.getId() : null;

                PaymentTransaction refundTxn = new PaymentTransaction();
                refundTxn.setUserId(studentUserId);
                refundTxn.setStudentId(profileId);
                refundTxn.setCoachingSessionId(id);
                refundTxn.setAmount(refundAmount);
                refundTxn.setOriginalAmount(refundAmount);
                refundTxn.setStatus(TransactionStatus.PAID);
                refundTxn.setTransactionType(TransactionType.COACHING_1_1);
                refundTxn.setProvider("SYSTEM_REFUND");
                refundTxn.setPaymentTime(LocalDateTime.now());
                refundTxn.setTxnRef("REFUND_COACH_" + id + "_" + studentUserId + "_" + System.currentTimeMillis());

                paymentRepo.save(refundTxn);
            }
        }

        // Đổi trạng thái lớp thành Canceled
        session.setStatus(ECoachingStatus.CANCELED);
        session.setCancelReason(reason);
        coachingRepo.save(session);
    }

    @Override
    public CoachingResponse getSessionDetail(Long id) {
        return convertToResponse(getSessionEntity(id));
    }

    @Override
    public CoachingResponse updateSession(Long id, CoachingCreateRequest req) {
        CoachingSession session = getSessionEntity(id);
        User currentUser = getCurrentUser();

        // 🌟 1. THÊM BẢO MẬT: Kiểm tra quyền sở hữu (Nếu không phải là Admin cấp cao)
        if (!isAdmin(currentUser) && !session.getCreatedBy().equals(currentUser.getId())) {
            throw new RuntimeException("Bạn không có quyền chỉnh sửa phiên Coaching do người khác tạo!");
        }
        if (session.getStartTime() != null) {
            // Lấy mốc thời gian trước giờ học 2 tiếng
            LocalDateTime deadline = session.getStartTime().minusHours(2);

            // Nếu bây giờ (now) đã vượt qua cái mốc deadline đó
            if (LocalDateTime.now().isAfter(deadline)) {
                // Kiểm tra xem có đang cố tình đổi Giảng viên không?
                if (req.getInstructorId() != null && !req.getInstructorId().equals(session.getInstructorId())) {
                    throw new RuntimeException("Không thể thay đổi Giảng viên khi phiên Coaching sắp diễn ra (dưới 2 giờ) hoặc đã bắt đầu!");
                }

                // Kiểm tra xem có đang cố tình đổi hoặc xóa Trợ giảng không?
                Long newOpId = req.getOperatorId();
                Long oldOpId = session.getOperatorId();
                if ((newOpId != null && !newOpId.equals(oldOpId)) || (newOpId == null && oldOpId != null)) {
                    throw new RuntimeException("Không thể thay đổi Trợ giảng khi phiên Coaching sắp diễn ra (dưới 2 giờ) hoặc đã bắt đầu!");
                }
            }
        }
        session.setTitle(req.getTitle());
        session.setDescription(req.getDescription());
        session.setStudentId(req.getStudentId());
        session.setInstructorId(req.getInstructorId());
        session.setFeedbackFormId(req.getFeedbackFormId());

        Long newOperatorId = req.getOperatorId();
        if (newOperatorId != null && !newOperatorId.equals(session.getOperatorId())) {

            // 🛠️ VALIDATE OPERATOR KHI CẬP NHẬT
            User op = userRepo.findById(newOperatorId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy Trợ giảng"));
            if (op.getRoles().stream().noneMatch(Role::getIsSystemRole)) {
                throw new RuntimeException("Người được chọn không có quyền làm Trợ giảng!");
            }

            session.setOperatorId(newOperatorId);
            session.setOperatorStatus(EOperatorStatus.PENDING);
            // Gửi mail mời trợ giảng mới...
        } else if (newOperatorId == null) {
            session.setOperatorId(null);
            session.setOperatorStatus(null);
        }
        return convertToResponse(coachingRepo.save(session));
    }

    @Override
    public void deleteSession(Long id) {
        coachingRepo.deleteById(id);
    }

    @Override
    @Transactional
    public CoachingResponse scheduleSession(Long id, CoachingScheduleRequest request) {
        CoachingSession session = getSessionEntity(id);
        User currentUser = getCurrentUser();

        // 🌟 2. THÊM BẢO MẬT: Kiểm tra quyền sở hữu khi Xếp lịch
        if (!isAdmin(currentUser) && !session.getCreatedBy().equals(currentUser.getId())) {
            throw new RuntimeException("Bạn không có quyền xếp lịch cho phiên Coaching do người khác tạo!");
        }
        if (Boolean.TRUE.equals(session.getIsPaid()) || session.getStatus() == ECoachingStatus.CONFIRMED) {

            // 1. Chặn sửa giá tiền
            if (request.getCost() != null && !request.getCost().equals(session.getCost())) {
                throw new RuntimeException("Lớp đã thanh toán/duyệt! Không thể thay đổi học phí. Vui lòng hủy lớp (hoàn tiền) và tạo lớp mới nếu muốn đổi giá.");
            }

            // 2. Chặn thay đổi thời gian tổng
            if (!request.getStartTime().equals(session.getStartTime()) || !request.getEndTime().equals(session.getEndTime())) {
                throw new RuntimeException("Lớp đã thanh toán/duyệt! Không thể thay đổi thời gian bắt đầu/kết thúc toàn khóa.");
            }

            // 3. Chặn thay đổi số lượng buổi học (Slots)
            List<CoachingSlot> currentSlots = coachingSlotRepo.findBySessionId(id);
            if (request.getSlots() != null && request.getSlots().size() != currentSlots.size()) {
                throw new RuntimeException("Lớp đã thanh toán/duyệt! Không thể thêm hoặc bớt số lượng buổi học.");
            }

            // Lưu ý: Ở đây ta VẪN CHO PHÉP sửa meetingLink (ví dụ Admin muốn đổi link Meet mới)
            session.setMeetingLink(request.getMeetingLink());

            // Cập nhật link cho các slot nếu có thay đổi
            if (request.getSlots() != null) {
                for (int i = 0; i < request.getSlots().size(); i++) {
                    // Chỉ cho phép cập nhật link, topic. Bỏ qua các trường time.
                    currentSlots.get(i).setMeetingLink(request.getSlots().get(i).getMeetingLink());
                }
                coachingSlotRepo.saveAll(currentSlots);
            }

            // Ghi lại thay đổi link
            coachingRepo.save(session);
            return convertToResponse(session); // Thoát sớm, không chạy các hàm xếp lịch bên dưới nữa
        }

        session.setStartTime(request.getStartTime());
        session.setEndTime(request.getEndTime());
        session.setMeetingLink(request.getMeetingLink());
        Long newOperatorId = request.getOperatorId();
        Long oldOperatorId = session.getOperatorId();

        if (newOperatorId != null) {
            // Nếu đổi người MỚI, HOẶC người cũ nhưng họ đã từng TỪ CHỐI -> Gửi lại thông báo
            if (!newOperatorId.equals(oldOperatorId) || EOperatorStatus.REJECTED.equals(session.getOperatorStatus())) {

                // 1. Kiểm tra quyền của Trợ giảng mới
                User op = userRepo.findById(newOperatorId)
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy Trợ giảng"));
                if (op.getRoles().stream().noneMatch(Role::getIsSystemRole)) {
                    throw new RuntimeException("Người được chọn không có quyền làm Trợ giảng!");
                }

                // 2. Cập nhật lại Trạng thái PENDING
                session.setOperatorId(newOperatorId);
                session.setOperatorStatus(EOperatorStatus.PENDING);

                // 3. Gửi thông báo
                String targetUrl = frontendUrl + "/operator/coaching-confirm?sessionId=" + session.getId();
                String emailTitle = "🎧 Yêu cầu hỗ trợ lớp Coaching: " + session.getTitle();
                String emailDescription = "Bạn vừa được xếp lịch làm Trợ giảng cho một lớp Coaching. Vui lòng xác nhận lịch trực.";

                // 🔥 ĐÃ REFACFOR: Sử dụng ClassAssignmentPayload thay vì Map
                NotificationPayloads.ClassAssignmentPayload payload = new NotificationPayloads.ClassAssignmentPayload(
                        op.getFullName(),             // recipientName
                        "Trợ giảng",                  // roleName
                        "Coaching 1-1: " + session.getTitle(), // 🔥 THÊM TIỀN TỐ CHO ĐẸP
                        emailDescription,             // description
                        targetUrl                     // targetUrl
                );

                notificationFacadeService.sendNotification(
                        op.getId(),
                        emailTitle,
                        emailDescription, // Vẫn truyền vào content để lưu DB Notification Web
                        targetUrl,
                        NotificationType.COACHING_11_OPERATOR_INVITE, // ✅ ĐÃ ĐỔI SANG ENUM MỚI
                        NotificationChannel.WEB_AND_EMAIL,
                        payload
                );
            }
        } else if (oldOperatorId != null) {
            // Nếu gửi lên OperatorId là null -> Xóa người phụ trách hiện tại
            session.setOperatorId(null);
            session.setOperatorStatus(null);
        }
        if (request.getGoogleEventId() != null) {
            session.setGoogleEventId(request.getGoogleEventId());
            if (EOperatorStatus.ACCEPTED.equals(session.getOperatorStatus()) && session.getOperatorId() != null) {
                userRepo.findById(session.getOperatorId()).ifPresent(operator -> {
                    try {
                        // 🔥 SỬA: Đổi googleAdminId thành null vì dùng Bot tự động
                        googleMeetService.addAttendeeToEvent(null, request.getGoogleEventId(), operator.getEmail());
                        log.info("✅ Đã tự động add Trợ giảng {} vào Calendar lúc xếp lịch.", operator.getEmail());
                    } catch (Exception e) {
                        log.error("❌ Lỗi khi add Operator vào Calendar lúc Xếp lịch: ", e);
                    }
                });
            }
        }

        if (request.getSlots() != null && !request.getSlots().isEmpty()) {
            for (var slotReq : request.getSlots()) {
                LocalDateTime sStart = slotReq.getStartTime();
                LocalDateTime sEnd = slotReq.getEndTime();

                if (sStart.isBefore(request.getStartTime()) || sEnd.isAfter(request.getEndTime())) {
                    throw new RuntimeException("Lỗi: Có buổi học được xếp lịch nằm ngoài khoảng thời gian dự kiến của cả khóa Coaching!");
                }

                // 1. Kiểm tra Giảng viên (Instructor)
                if (session.getInstructorId() != null) {
                    scheduleValidator.validateUserAvailability(
                            session.getInstructorId(), sStart, sEnd, "Giảng viên", id, null
                    );
                }

                // 2. Kiểm tra Trợ giảng (Operator)
                if (session.getOperatorId() != null) {
                    scheduleValidator.validateUserAvailability(
                            session.getOperatorId(), sStart, sEnd, "Trợ giảng", id, null
                    );
                }

                // 3. Kiểm tra Học viên (Student)
                if (session.getStudentId() != null) {
                    scheduleValidator.validateUserAvailability(
                            session.getStudentId(), sStart, sEnd, "Học viên", id, null
                    );
                }
            }
        }

        if (request.getCost() != null) {
            session.setCost(request.getCost());
        }
        session.setStatus(ECoachingStatus.SCHEDULED);

        coachingSlotRepo.deleteBySessionId(id);
        if (request.getSlots() != null && !request.getSlots().isEmpty()) {
            List<CoachingSlot> newSlots = request.getSlots().stream().map(slotReq ->
                    CoachingSlot.builder()
                            .startTime(slotReq.getStartTime())
                            .endTime(slotReq.getEndTime())
                            .topic(slotReq.getTopic())
                            .meetingLink(slotReq.getMeetingLink() != null ? slotReq.getMeetingLink() : request.getMeetingLink())
                            .operatorId(session.getOperatorId())
                            .operatorStatus(session.getOperatorStatus() != null ? session.getOperatorStatus().name() : "PENDING")
                            .method(slotReq.getMethod() != null ? slotReq.getMethod() : "ONLINE")
                            .sessionId(id)
                            // 🔥 ĐÂY LÀ DÒNG QUAN TRỌNG NHẤT BỊ THIẾU: Truyền ID sự kiện xuống Slot
                            .googleEventId(request.getGoogleEventId())
                            .build()
            ).collect(Collectors.toList());
            coachingSlotRepo.saveAll(newSlots);
        }

        return convertToResponse(coachingRepo.save(session));
    }

    // Trong hàm changeStatus
    @Override
    @Transactional
    public void changeStatus(Long id, ECoachingStatus status) {
        CoachingSession session = getSessionEntity(id);

        if (status == ECoachingStatus.CONFIRMED) {

            // 1. Validate Trợ giảng[cite: 16]
            if (session.getOperatorId() != null && session.getOperatorStatus() != EOperatorStatus.ACCEPTED) {
                throw new RuntimeException("Không thể duyệt! Trợ giảng được phân công chưa xác nhận (hoặc đã từ chối) lớp này.");
            }

            // 2. Validate Thanh toán[cite: 16]
            var studentProfile = studentProfileRepo.findByUserId(session.getStudentId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ học viên!"));
            Long profileId = studentProfile.getId();

            long count = paymentRepo.countByCoachingSessionIdAndStudentIdAndStatus(
                    session.getId(),
                    profileId,
                    TransactionStatus.PAID
            );
            if (count == 0) {
                throw new RuntimeException("Sinh viên chưa thanh toán học phí!");
            }
            session.setIsPaid(true);

            // 🌟 3. TỰ ĐỘNG GENERATE LINK MEET (NẾU CHƯA CÓ)[cite: 16]
            if (session.getMeetingLink() == null || session.getMeetingLink().isEmpty()) {
                try {
                    // Thu thập danh sách Email khách mời (Học viên, Giảng viên, Trợ giảng)
                    List<String> guestEmails = new java.util.ArrayList<>();

                    // Lấy email từ UserRepository cho từng đối tượng
                    userRepo.findById(session.getStudentId()).ifPresent(u -> guestEmails.add(u.getEmail()));
                    userRepo.findById(session.getInstructorId()).ifPresent(u -> guestEmails.add(u.getEmail()));
                    if (session.getOperatorId() != null) {
                        userRepo.findById(session.getOperatorId()).ifPresent(u -> guestEmails.add(u.getEmail()));
                    }

                    // Gọi GoogleMeetServiceIMPL khớp chính xác với phương thức bạn cung cấp
                    // Tham số: adminId, classTitle, guestEmails, startTime, endTime
                    MeetingInfoRequest meetData = googleMeetService.createMeetingForAdmin(
                            session.getCreatedBy(),
                            session.getTitle(),
                            guestEmails,
                            session.getStartTime(),
                            session.getEndTime()
                    );

                    // Cập nhật link và Event ID vào Session
                    session.setMeetingLink(meetData.getLink());
                    session.setGoogleEventId(meetData.getGoogleEventId());

                    // Cập nhật link xuống tất cả các Slot con[cite: 16]
                    List<CoachingSlot> slots = coachingSlotRepo.findBySessionId(session.getId());
                    for (CoachingSlot slot : slots) {
                        // Chỉ cập nhật nếu slot chưa có link riêng biệt
                        if (slot.getMeetingLink() == null || slot.getMeetingLink().isEmpty()) {
                            slot.setMeetingLink(meetData.getLink());
                            slot.setGoogleEventId(meetData.getGoogleEventId());
                        }
                    }
                    coachingSlotRepo.saveAll(slots);

                    log.info("Tự động tạo link Meet thành công khi duyệt lớp {}", session.getId());

                } catch (Exception e) {
                    log.error("Không thể tự động tạo link Meet khi duyệt lớp {}: ", session.getId(), e);
                }
            }

        } else if (status == ECoachingStatus.COMPLETED) {
            if (session.getStatus() != ECoachingStatus.CONFIRMED) {
                throw new RuntimeException("Chỉ có thể hoàn thành phiên Coaching khi nó đang ở trạng thái ĐÃ XÁC NHẬN (CONFIRMED)!");
            }
        } else if (status == ECoachingStatus.CANCELED) {
            if (session.getStatus() == ECoachingStatus.COMPLETED) {
                throw new RuntimeException("Không thể hủy một phiên Coaching đã hoàn thành!");
            }
        }

        session.setStatus(status);
        coachingRepo.save(session);
    }

    private CoachingResponse convertToResponse(CoachingSession session) {
        List<CoachingSlot> sessionSlots = coachingSlotRepo.findBySessionId(session.getId());

        // 🌟 1. LẤY THÔNG TIN GIẢNG VIÊN
        String instructorName = null;
        String instructorEmail = null;
        if (session.getInstructorId() != null) {
            User instUser = userRepo.findById(session.getInstructorId()).orElse(null);
            if (instUser != null) {
                instructorEmail = instUser.getEmail();
                instructorName = instructorProfileRepo.findByUserId(session.getInstructorId())
                        .map(org.example.goalinproject.entity.InstructorProfile::getFullName)
                        .orElse(instructorEmail);
            }
        }

        // 🌟 2. LẤY THÔNG TIN TRỢ GIẢNG
        String operatorName = null;
        String operatorEmail = null;
        if (session.getOperatorId() != null) {
            User opUser = userRepo.findById(session.getOperatorId()).orElse(null);
            if (opUser != null) {
                operatorEmail = opUser.getEmail();
                // Vì CoachingServiceImpl hiện tại chưa inject StaffProfileRepository,
                // ta tạm dùng Email làm tên hiển thị, hoặc bạn có thể inject thêm vào constructor.
                operatorName = opUser.getEmail();
            }
        }

        // 🌟 3. LẤY THÔNG TIN HỌC VIÊN
        String studentName = null;
        String studentEmail = null;
        if (session.getStudentId() != null) {
            User stUser = userRepo.findById(session.getStudentId()).orElse(null);
            if (stUser != null) {
                studentEmail = stUser.getEmail();
                studentName = studentProfileRepo.findByUserId(session.getStudentId())
                        .map(StudentProfiles::getFullName)
                        .orElse(studentEmail);
            }
        }

        return CoachingResponse.builder()
                .id(session.getId())
                .title(session.getTitle())
                .description(session.getDescription())
                .studentId(session.getStudentId())
                .instructorId(session.getInstructorId())
                .status(session.getStatus() != null ? session.getStatus().name() : null)
                .cost(session.getCost())
                .startTime(session.getStartTime())
                .endTime(session.getEndTime())
                .meetingLink(session.getMeetingLink())
                .isPaid(session.getIsPaid())
                .operatorId(session.getOperatorId())
                .operatorStatus(session.getOperatorStatus())
                .googleEventId(session.getGoogleEventId())
                .feedbackFormId(session.getFeedbackFormId())
                .createdAt(session.getCreatedAt())
                .slots(sessionSlots)
                .createdBy(session.getCreatedBy())
                .instructorName(instructorName)
                .instructorEmail(instructorEmail)
                .operatorName(operatorName)
                .operatorEmail(operatorEmail)
                .studentName(studentName)
                .studentEmail(studentEmail)
                .build();
    }

    @Override
    @Transactional
    public void handleOperatorDecision(Long sessionId, boolean isAccepted) {
        CoachingSession session = getSessionEntity(sessionId);
        User admin = userRepo.findById(session.getCreatedBy()).orElse(null);

        if (isAccepted) {
            session.setOperatorStatus(EOperatorStatus.ACCEPTED);

            if (session.getGoogleEventId() != null && session.getOperatorId() != null) {
                userRepo.findById(session.getOperatorId()).ifPresent(operator -> {
                    try {
                        // 🔥 SỬA: Đổi admin.getId() thành null vì dùng Bot tự động
                        googleMeetService.addAttendeeToEvent(null, session.getGoogleEventId(), operator.getEmail());
                        log.info("Đã add Trợ giảng {} vào Calendar khi họ Accept Session", operator.getEmail());
                    } catch (Exception e) {
                        log.error("Không thể add operator vào Calendar: ", e);
                    }
                });
            }
        } else {
            session.setOperatorStatus(EOperatorStatus.REJECTED);
            String targetUrl = frontendUrl + "/admin/coaching-sessions";
            if (admin != null) {
                notificationFacadeService.sendNotification(
                        admin.getId(),
                        "❌ Trợ giảng từ chối lớp: " + session.getTitle(),
                        "Nhân viên hỗ trợ đã từ chối nhận lớp Coaching này. Vui lòng gán Trợ giảng khác.",
                        targetUrl,
                        null,
                        NotificationChannel.WEB_AND_EMAIL
                );
            }
        }
        coachingRepo.save(session);
    }

    @Override
    public List<CoachingResponse> getMyPendingPayments() {
        User currentUser = getCurrentUser(); // Lấy user đang login

        List<ECoachingStatus> validStatuses = List.of(ECoachingStatus.SCHEDULED, ECoachingStatus.CONFIRMED);

        List<CoachingSession> sessions = coachingRepo.findPendingPaymentSessions(
                currentUser.getId(),
                validStatuses
        );

        return sessions.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MyCoachingResponse> getMyCoachingSchedule(Long userId) {
        // 1. Tìm Student Profile từ userId của Token
        StudentProfiles student = studentProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Student profile not found for user id: " + userId));

        // 2. Lấy danh sách Coaching của học viên này (Chỉ lấy cái đã thanh toán / xác nhận)
        // Nếu bạn muốn lấy cả chưa thanh toán thì dùng hàm findByStudentIdOrderByStartTimeDesc
        List<CoachingSession> sessions = coachingRepo.findByStudentIdAndIsPaidTrueOrderByStartTimeDesc(userId);
        log.info("getMyCoachingSchedule: sessions: " + sessions);

        // 3. Map sang DTO
        return sessions.stream().map(session -> {
            String instructorName = "Mentor GoalIn";
            String instructorAvatar = null;

            // Truy xuất tên Mentor
            if (session.getInstructorId() != null) {
                InstructorProfile instructor = instructorProfileRepo.findById(session.getInstructorId()).orElse(null);
                if (instructor != null && instructor.getUser() != null) {
                    instructorName = instructor.getUser().getFullName();
                    instructorAvatar = instructor.getAvatar();
                }
            }

            List<MyCoachingSlotResponse> slotResponses = coachingSlotRepo.findBySessionIdOrderByStartTimeAsc(session.getId())
                    .stream()
                    .map(slot -> MyCoachingSlotResponse.builder()
                            .id(slot.getId())
                            .topic(slot.getTopic())
                            .startTime(slot.getStartTime())
                            .endTime(slot.getEndTime())
                            .meetingLink(slot.getMeetingLink())
                            .status(slot.getStatus())
                            .build())
                    .collect(Collectors.toList());

            return MyCoachingResponse.builder()
                    .id(session.getId())
                    .title(session.getTitle())
                    .description(session.getDescription())
                    .instructorId(session.getInstructorId())
                    .instructorName(instructorName)
                    .instructorAvatar(instructorAvatar)
                    .startTime(session.getStartTime())
                    .endTime(session.getEndTime())
                    .meetingLink(session.getMeetingLink())
                    .status(session.getStatus() != null ? session.getStatus().name() : "SCHEDULED")
                    .isPaid(session.getIsPaid())
                    .feedbackFormId(session.getFeedbackFormId())
                    .slots(slotResponses)
                    .build();
        }).collect(Collectors.toList());
    }

@Override
@Transactional
public PaymentTransactionResponse payForCoaching(Long sessionId, Long userId, PayCoachingRequest request) {
    // 1. Tìm buổi coaching
    CoachingSession session = coachingRepo.findById(sessionId)
            .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND));

    if (Boolean.TRUE.equals(session.getIsPaid())) {
        throw new AppException(ErrorCode.PAYMENT_ALREADY_PROCESSED);
    }

    // 2. Tính tiền (Áp dụng referralCode nếu có)
    double finalAmountDouble = session.getCost();
    BigDecimal amountToDeduct = BigDecimal.valueOf(finalAmountDouble);

    // 3. XỬ LÝ THANH TOÁN BẰNG VÍ
    if ("WALLET".equalsIgnoreCase(request.getPaymentMethod())) {

        walletService.deductBalance(userId, amountToDeduct, session.getId(), "Thanh toán Coaching 1-1: " + session.getTitle());

        session.setIsPaid(true);
        coachingRepo.save(session);

        Long profileId = studentProfileRepo.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy student id")).getId();

        // CHỈ CẦN TẠO MỚI GIAO DỊCH PAID LÀ ĐƯỢC, BỎ ĐOẠN TÌM GIAO DỊCH PENDING
        String newTxnRef = "COACH-WL-" + System.currentTimeMillis() + "-" + session.getId();
        PaymentTransaction newTxn = new PaymentTransaction();
        newTxn.setUserId(userId);
        newTxn.setCoachingSessionId(session.getId());
        newTxn.setAmount(amountToDeduct);
        newTxn.setStatus(TransactionStatus.PAID);
        newTxn.setTransactionType(TransactionType.COACHING_1_1);
        newTxn.setTxnRef(newTxnRef);
        newTxn.setStudentId(profileId);
        newTxn.setProvider("WALLET");
        newTxn.setPaymentTime(LocalDateTime.now());
        paymentRepo.save(newTxn);

        return PaymentTransactionResponse.builder()
                .status("paid")
                .mockMessage("Thanh toán ví thành công")
                .paymentUrl(null)
                .build();
    }

    // 4. XỬ LÝ VNPAY (LOGIC MỚI)
    if ("VNPAY".equalsIgnoreCase(request.getPaymentMethod())) {

        // 4.1 Tạo mã giao dịch mới giống định dạng trong DB của bạn
        String newTxnRef = "COACH-" + System.currentTimeMillis() + "-" + session.getId();

        // 4.2 TẠO VÀ LƯU PAYMENT TRANSACTION VÀO DATABASE TRƯỚC
        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setUserId(userId);
        transaction.setCoachingSessionId(session.getId());
        transaction.setAmount(amountToDeduct);
        transaction.setStatus(TransactionStatus.PENDING); // Trạng thái đang chờ
        transaction.setTransactionType(TransactionType.COACHING_1_1);
        transaction.setTxnRef(newTxnRef); // Gán mã vừa tạo
        transaction.setStudentId(studentProfileRepo.findByUserId(userId).orElseThrow( () -> new RuntimeException("Khong tim thay student id")).getId());
        transaction.setProvider("VNPAY");

        // Nếu có xử lý Voucher/Referral ở bước tạo đơn thì set ID vào đây
        // transaction.setVoucherIssuanceId(request.getVoucherIssuanceId());

        paymentRepo.save(transaction); // BẮT BUỘC lưu xuống DB để tí nữa callback còn tìm thấy

        // 4.3 Truyền mã newTxnRef MỚI vào service tạo link VNPAY
        String paymentUrl = vnPayService.createPaymentUrl((long) finalAmountDouble, newTxnRef, null, null);

        return PaymentTransactionResponse.builder()
                .status("pending")
                .mockMessage("Đang chuyển hướng sang VNPAY...")
                .paymentUrl(paymentUrl) // Trả URL thật về cho Frontend
                .build();
    }

    throw new AppException(ErrorCode.INVALID_PAYMENT_METHOD);
}

    @Override
    @Transactional
    public VnPayIpnResponse processVnPayIPN(HttpServletRequest request) {
        try {
            // 1. Kiểm tra chữ ký bảo mật từ VNPAY (Chống hacker gọi API ảo)
            if (!vnPayService.validateSignature(request)) {
                log.warn("VNPAY IPN Coaching: Sai chữ ký (Invalid Signature)");
                return new VnPayIpnResponse("97", "Invalid Signature");
            }

            String txnRef = request.getParameter("vnp_TxnRef");
            String vnpResponseCode = request.getParameter("vnp_ResponseCode");

            // 2. Tách lấy ID của lớp Coaching từ chuỗi "COACHING_{id}"
            if (txnRef == null || !txnRef.startsWith("COACHING_")) {
                return new VnPayIpnResponse("01", "Order not found");
            }

            Long sessionId;
            try {
                sessionId = Long.parseLong(txnRef.replace("COACHING_", ""));
            } catch (NumberFormatException e) {
                return new VnPayIpnResponse("01", "Invalid Order ID");
            }

            // 3. Tìm Session trong Database
            CoachingSession session = coachingRepo.findById(sessionId).orElse(null);
            if (session == null) {
                return new VnPayIpnResponse("01", "Order not found");
            }

            if (Boolean.TRUE.equals(session.getIsPaid())) {
                return new VnPayIpnResponse("02", "Order already confirmed");
            }

            if ("00".equals(vnpResponseCode)) {
                session.setIsPaid(true);
                coachingRepo.save(session);

                log.info("✅ VNPAY IPN: Thanh toán thành công cho lớp Coaching ID = {}", sessionId);
            } else {
                log.warn("❌ VNPAY IPN: Giao dịch thất bại hoặc bị hủy cho Coaching ID = {}, Mã lỗi VNPAY = {}", sessionId, vnpResponseCode);
            }

            // 6. Trả về mã 00 cho VNPAY biết Server mình đã ghi nhận xong, đừng gọi lại nữa
            return new VnPayIpnResponse("00", "Confirm Success");

        } catch (Exception e) {
            log.error("Lỗi Exception khi xử lý IPN VNPAY cho Coaching: ", e);
            return new VnPayIpnResponse("99", "Unknown error");
        }
    }
}
