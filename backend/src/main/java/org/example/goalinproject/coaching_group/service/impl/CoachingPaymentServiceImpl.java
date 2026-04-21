package org.example.goalinproject.coaching_group.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.response.CoachingPaymentResponse;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.coaching_group.enums.JourneyStatus;
import org.example.goalinproject.coaching_group.service.CoachingPaymentService;
import org.example.goalinproject.common.payment.vnpay.service.VnPayService;
import org.example.goalinproject.enrollment.dto.response.VnPayIpnResponse;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CoachingPaymentServiceImpl implements CoachingPaymentService {

    private final PaymentTransactionRepository paymentRepository;
    private final VnPayService vnPayService; // Tái sử dụng service VNPAY chung của dự án
    private final ClassBookingRepository classBookingRepository;
    private final ClassParticipationRepository classParticipationRepository;
    private final StudentProfileRepository studentProfileRepository;

    private final CoachingPathwayRepository pathwayRepository;
    private final PathwaySessionRepository pathwaySessionRepository;
    private final StudentJourneyRepository studentJourneyRepository;
    private final ObjectMapper objectMapper; // Để sinh chuỗi JSON Snapshot

    // =================================================================
    // 1. XỬ LÝ CALLBACK (USER TRỞ VỀ TỪ VNPAY SAU KHI THANH TOÁN XONG)
    // =================================================================
    @Override
    @Transactional
    public CoachingPaymentResponse handlePaymentCallback(HttpServletRequest request) {
        if (!vnPayService.validateSignature(request)) {
            log.error("VNPAY Checksum Failed for IP: {}", request.getRemoteAddr());
            throw new RuntimeException("Chữ ký VNPAY không hợp lệ");
        }

        String vnp_TxnRef = request.getParameter("vnp_TxnRef");
        String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
        String vnp_TransactionNo = request.getParameter("vnp_TransactionNo");

        PaymentTransaction txn = paymentRepository.findByTxnRef(vnp_TxnRef)
                .orElseThrow(() -> new RuntimeException("Giao dịch không tồn tại"));

        // Chặn xử lý lặp
        if (txn.getStatus() == TransactionStatus.PAID) {
            return CoachingPaymentResponse.builder()
                    .transactionId(txn.getId())
                    .status("PAID")
                    .message("Giao dịch đã được xử lý thành công trước đó.")
                    .build();
        }

        if ("00".equals(vnp_ResponseCode)) {
            // Thanh toán thành công -> Cập nhật trạng thái
            processSuccessfulPayment(txn, vnp_TransactionNo);

            return CoachingPaymentResponse.builder()
                    .transactionId(txn.getId())
                    .status("PAID")
                    .message("Thanh toán thành công.")
                    .build();
        } else {
            // Thanh toán thất bại hoặc user bấm hủy
            txn.setStatus(TransactionStatus.FAILED);
            txn.setTransactionNo(vnp_TransactionNo);
            paymentRepository.save(txn);

            // Xử lý hoàn tác cho Booking nếu cần thiết (Optional)
            handleFailedPayment(txn);

            throw new RuntimeException("Thanh toán thất bại hoặc giao dịch đã bị hủy.");
        }
    }

    // =================================================================
    // 2. XỬ LÝ IPN (SERVER VNPAY GỌI NGẦM SERVER CỦA MÌNH)
    // =================================================================
    @Override
    @Transactional
    public VnPayIpnResponse processIpn(HttpServletRequest request) {
        try {
            if (!vnPayService.validateSignature(request)) {
                return new VnPayIpnResponse("97", "Invalid Checksum");
            }

            String vnp_TxnRef = request.getParameter("vnp_TxnRef");
            String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
            String vnp_Amount = request.getParameter("vnp_Amount");
            String vnp_TransactionNo = request.getParameter("vnp_TransactionNo"); // Lấy Transaction No từ IPN

            PaymentTransaction txn = paymentRepository.findByTxnRef(vnp_TxnRef).orElse(null);
            if (txn == null) return new VnPayIpnResponse("01", "Order not found");

            long vnpAmount = Long.parseLong(vnp_Amount) / 100;
            if (txn.getAmount().compareTo(BigDecimal.valueOf(vnpAmount)) != 0) {
                return new VnPayIpnResponse("04", "Invalid Amount");
            }

            if (txn.getStatus() == TransactionStatus.PAID) {
                return new VnPayIpnResponse("02", "Order already confirmed");
            }

            if ("00".equals(vnp_ResponseCode)) {
                log.info("IPN Coaching Group Success: {}", vnp_TxnRef);
                processSuccessfulPayment(txn, vnp_TransactionNo);
            } else {
                txn.setStatus(TransactionStatus.FAILED);
                paymentRepository.save(txn);
                handleFailedPayment(txn);
            }

            return new VnPayIpnResponse("00", "Confirm Success");
        } catch (Exception e) {
            log.error("IPN Exception: ", e);
            return new VnPayIpnResponse("99", "Unknown Error");
        }
    }

    // =================================================================
    // HÀM PRIVATE: XỬ LÝ KHI GIAO DỊCH VNPAY THÀNH CÔNG (MÃ 00)
    // =================================================================
    // =================================================================
    // HÀM PRIVATE: XỬ LÝ KHI GIAO DỊCH VNPAY THÀNH CÔNG (MÃ 00)
    // =================================================================
    private void processSuccessfulPayment(PaymentTransaction txn, String vnp_TransactionNo) {
        // 1. Cập nhật giao dịch thành công
        txn.setStatus(TransactionStatus.PAID);
        txn.setPaymentTime(LocalDateTime.now());
        txn.setTransactionNo(vnp_TransactionNo);
        paymentRepository.save(txn);

        // 2. Trích xuất thông tin từ txnRef (Định dạng: PREFIX_BOOKINGID_TIMESTAMP)
        String txnRef = txn.getTxnRef();
        String[] parts = txnRef.split("_");

        if (parts.length >= 2) {
            try {
                String prefix = parts[0];
                Long bookingId = Long.parseLong(parts[1]);

                ClassBooking booking = classBookingRepository.findById(bookingId).orElse(null);
                if (booking != null) {

                    // TRƯỜNG HỢP 1: ĐẶT CỌC 30% THÀNH CÔNG -> CHỈ VÀO BỂ CHỜ (WAITING)
                    if ("DEP".equals(prefix)) {
                        booking.setStatus(BookingStatus.WAITING);
                        classBookingRepository.save(booking);
                        log.info("Booking {} moved to WAITING pool after successful deposit.", bookingId);

                        // ❌ ĐÃ XÓA DÒNG `createStudentJourneySnapshot` Ở ĐÂY ❌
                        // Mới cọc 30% thì chưa in vé tàu (Chưa cho trạng thái IN_PROGRESS)
                    }

                    // TRƯỜNG HỢP 2: ĐÓNG NỐT 70% THÀNH CÔNG -> XÁC NHẬN VÀO LỚP VÀ IN VÉ TÀU
                    else if ("FIN".equals(prefix)) {
                        booking.setStatus(BookingStatus.CONFIRMED);
                        booking.setIsFullyPaid(true);
                        booking.setWaitingSince(LocalDateTime.now());
                        classBookingRepository.save(booking);

                        ClassParticipation participation = new ClassParticipation();
                        participation.setClassId(booking.getMatchedClassId());
                        Long profileId = studentProfileRepository.findByUserId(booking.getStudentId()).get().getId();
                        participation.setStudentId(profileId);
                        participation.setLeadStatus(org.example.goalinproject.class_preparation.enums.LeadStatus.CONVERTED);
                        participation.setStatus(org.example.goalinproject.enrollment.enums.ParticipationStatus.REGISTERED);
                        classParticipationRepository.save(participation);

                        log.info("Booking {} CONFIRMED. Student {} officially joined class {}.",
                                bookingId, booking.getStudentId(), booking.getMatchedClassId());

                        // 🔥 ĐÃ CHUYỂN DÒNG NÀY XUỐNG ĐÂY: Chỉ in Vé tàu (Student Journey) khi đã đóng 100%
                        // Lưu ý: Lúc này booking.getPathwayId() mới là chuẩn xác (ID của gói).
                        // Trước đó code cũ lấy blueprintId là sai bét.
                        if (booking.getPathwayId() != null) {
                            createStudentJourneySnapshot(booking.getStudentId(), booking.getPathwayId());
                        } else {
                            log.error("Không thể in vé tàu cho Booking {}: Bị thiếu Pathway ID!", bookingId);
                        }
                    }
                }
            } catch (NumberFormatException e) {
                log.error("Failed to parse booking ID from txnRef: {}", txnRef);
            }
        }
    }

    /**
     * Hàm phụ trợ: Đóng băng (Snapshot) lộ trình thành JSON và lưu vào Hành trình học viên
     */
    private void createStudentJourneySnapshot(Long userId, Long pathwayId) {
        log.info("Bắt đầu tạo Snapshot Hành trình cho User {} mua Gói Pathway {}", userId, pathwayId);

        // 1. Lấy thông tin Gói (Pathway)
        CoachingPathway pathway = pathwayRepository.findById(pathwayId)
                .orElseThrow(() -> new RuntimeException("Gói lộ trình không tồn tại!"));

        // 2. Lấy cấu trúc các buổi học (Sessions) của gói đó tại THỜI ĐIỂM HIỆN TẠI
        List<PathwaySession> sessions = pathwaySessionRepository.findByPathwayIdOrderBySessionIndexAsc(pathwayId);

        if (sessions.isEmpty()) {
            log.warn("Gói Pathway {} chưa được cấu hình buổi học nào!", pathwayId);
            return;
        }

        // 3. Đóng gói thành mảng JSON
        ArrayNode snapshotArray = objectMapper.createArrayNode();
        for (PathwaySession session : sessions) {
            ObjectNode sessionNode = objectMapper.createObjectNode();
            sessionNode.put("session_index", session.getSessionIndex());
            sessionNode.put("blueprint_id", session.getBlueprintId());
            snapshotArray.add(sessionNode);
        }

        StudentProfiles studentProfiles = studentProfileRepository.findByUserId(userId).get();
        if (studentProfiles == null) {
            return;
        }

        // 4. Lưu vào Database (In vé tàu)
        StudentJourney journey = StudentJourney.builder()
                .studentId(studentProfiles.getId())
                .pathwayId(pathway.getId())
                .totalPurchasedSessions(pathway.getTotalSessions())
                .currentSessionIndex(1) // Mới mua thì luôn bắt đầu từ buổi 1
                .pathwaySnapshot(snapshotArray.toString())
                .status(JourneyStatus.IN_PROGRESS)
                .build();

        studentJourneyRepository.save(journey);
        log.info("✅ Đã phát vé Hành trình thành công cho User {} với {} buổi học.", userId, pathway.getTotalSessions());
    }

    // Hàm xử lý dự phòng nếu thanh toán thất bại (Optional)
    private void handleFailedPayment(PaymentTransaction txn) {
        String txnRef = txn.getTxnRef();
        String[] parts = txnRef.split("_");
        if (parts.length >= 2) {
            try {
                String prefix = parts[0];
                Long bookingId = Long.parseLong(parts[1]);

                // Nếu đặt cọc thất bại, hủy luôn lệnh Booking (hoặc giữ trạng thái PENDING_DEPOSIT)
                if ("DEP".equals(prefix)) {
                    ClassBooking booking = classBookingRepository.findById(bookingId).orElse(null);
                    if (booking != null && booking.getStatus() == BookingStatus.PENDING_DEPOSIT) {
                        booking.setStatus(BookingStatus.CANCELLED);
                        classBookingRepository.save(booking);
                        log.info("Booking {} CANCELLED due to failed deposit payment.", bookingId);
                    }
                }
            } catch (Exception e) {
                log.error("Error handling failed payment fallback", e);
            }
        }
    }
}