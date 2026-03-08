package org.example.goalinproject.coachinggroup.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coachinggroup.dto.request.CreateDepositRequest;
import org.example.goalinproject.coachinggroup.dto.request.CreateFinalizeRequest;
import org.example.goalinproject.coachinggroup.service.GroupCoachingPaymentService;
import org.example.goalinproject.common.payment.vnpay.service.VnPayService;
import org.example.goalinproject.entity.GroupCoachingRequest;
import org.example.goalinproject.entity.PaymentTransaction;
import org.example.goalinproject.enrollment.enums.TransactionType;
import org.example.goalinproject.entity.ServiceEntity;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.repository.GroupCoachingRequestRepository;
import org.example.goalinproject.repository.PaymentTransactionRepository;
import org.example.goalinproject.repository.ServiceEntityRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroupCoachingPaymentServiceImpl implements GroupCoachingPaymentService {

    private final PaymentTransactionRepository paymentRepository;
    private final GroupCoachingRequestRepository requestRepository;
    private final VnPayService vnPayService;
    private final ServiceEntityRepository serviceRepository;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    // ==================================================================================
    // 1. TẠO URL THANH TOÁN CỌC (DEPOSIT)
    // ==================================================================================
    @Override
    @Transactional
    public String createDepositUrl(Long userId, CreateDepositRequest dto, String clientIp) {
        // 1. Validate
        GroupCoachingRequest coachingRequest = requestRepository.findById(dto.getRequestId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu Group Coaching ID: " + dto.getRequestId()));

        if (!coachingRequest.getUserId().equals(userId)) {
            throw new RuntimeException("Bạn không có quyền thanh toán cho yêu cầu này.");
        }

        if (!"PENDING_DEPOSIT".equals(coachingRequest.getStatus())) {
            throw new RuntimeException("Yêu cầu không ở trạng thái chờ cọc. Trạng thái hiện tại: " + coachingRequest.getStatus());
        }

        // 2. Logic tiền cọc (Fix cứng 500k)
        BigDecimal depositAmount = new BigDecimal("500000");

        // 3. Tạo Ref: GC_DEP_{ID}_{TIME} (DEP = Deposit)
        // Format này để phân biệt với FIN (Finalize)
        String txnRef = "GC_DEP_" + coachingRequest.getId() + "_" + System.currentTimeMillis();

        // 4. Lưu Transaction PENDING
        PaymentTransaction txn = PaymentTransaction.builder()
                .userId(userId)
                .amount(depositAmount)
                .status(TransactionStatus.PENDING)
                .transactionType(TransactionType.GROUP_COACHING)
                .provider("VNPAY")
                .currency("VND")
                .txnRef(txnRef)
                .bankCode(dto.getBankCode())
                .createdAt(LocalDateTime.now())
                .build();

        paymentRepository.save(txn);

        // 5. Tạo URL VNPAY (Trỏ về Backend Callback)
        String returnUrl = "http://localhost:8080/api/v1/group-coaching/payments/callback";

        return vnPayService.createPaymentUrl(depositAmount.longValue(), txnRef, clientIp, returnUrl);
    }

    // ==================================================================================
    // 2. TẠO URL THANH TOÁN NỐT (FINALIZE)
    // ==================================================================================
    @Override
    @Transactional
    public String createFinalizeUrl(Long userId, CreateFinalizeRequest dto, String clientIp) {
        // 1. Validate
        GroupCoachingRequest coachingRequest = requestRepository.findById(dto.getRequestId())
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!coachingRequest.getUserId().equals(userId)) {
            throw new RuntimeException("Access Denied");
        }

        if (!"MATCHED".equals(coachingRequest.getStatus())) {
            throw new RuntimeException("Yêu cầu chưa được xếp lớp hoặc đã hoàn thành. Status: " + coachingRequest.getStatus());
        }

        // 2. Tính tiền còn thiếu
        ServiceEntity service = serviceRepository.findById(coachingRequest.getServiceId())
                .orElseThrow(() -> new RuntimeException("Service not found"));

        BigDecimal totalPrice = service.getDefaultPrice();
        BigDecimal depositPaid = new BigDecimal("500000");

        BigDecimal remainingAmount = totalPrice.subtract(depositPaid);

        if (remainingAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Số tiền còn lại không hợp lệ hoặc đã thanh toán đủ.");
        }

        // 3. Tạo Ref: GC_FIN_{ID}_{TIME} (FIN = Finalize)
        String txnRef = "GC_FIN_" + coachingRequest.getId() + "_" + System.currentTimeMillis();

        // 4. Lưu Transaction PENDING
        PaymentTransaction txn = PaymentTransaction.builder()
                .userId(userId)
                .amount(remainingAmount)
                .status(TransactionStatus.PENDING)
                .transactionType(TransactionType.GROUP_COACHING)
                .provider("VNPAY")
                .currency("VND")
                .txnRef(txnRef)
                .bankCode(dto.getBankCode())
                .createdAt(LocalDateTime.now())
                .build();

        paymentRepository.save(txn);

        // 5. Tạo URL VNPAY (Vẫn dùng chung 1 Callback URL)
        String returnUrl = "http://localhost:8080/api/v1/group-coaching/payments/callback";

        return vnPayService.createPaymentUrl(remainingAmount.longValue(), txnRef, clientIp, returnUrl);
    }

    // ==================================================================================
    // 3. XỬ LÝ CALLBACK CHUNG (CHO CẢ 2 TRƯỜNG HỢP)
    // ==================================================================================
    @Override
    @Transactional
    public String handleDepositCallback(HttpServletRequest request) {
        // 1. Checksum
        if (!vnPayService.validateSignature(request)) {
            log.error("VNPAY Checksum Failed");
            return buildRedirectUrl(frontendUrl + "/payment-failed", "Signature Invalid", null);
        }

        String vnp_TxnRef = request.getParameter("vnp_TxnRef");
        String vnp_ResponseCode = request.getParameter("vnp_ResponseCode");
        String vnp_TransactionNo = request.getParameter("vnp_TransactionNo");
        String vnp_BankCode = request.getParameter("vnp_BankCode");

        PaymentTransaction txn = paymentRepository.findByTxnRef(vnp_TxnRef)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + vnp_TxnRef));

        if (txn.getStatus() == TransactionStatus.PAID) {
            return buildRedirectUrl(frontendUrl + "/group-coaching/payment-result", "Success", txn.getId());
        }

        // 2. Xử lý kết quả
        if ("00".equals(vnp_ResponseCode)) {
            // === THÀNH CÔNG ===
            log.info("Payment Success: {}", vnp_TxnRef);

            txn.setStatus(TransactionStatus.PAID);
            txn.setTransactionNo(vnp_TransactionNo);
            txn.setBankCode(vnp_BankCode);
            txn.setPaymentTime(LocalDateTime.now());
            paymentRepository.save(txn);

            // 3. Cập nhật trạng thái đơn (Logic phân loại ở đây)
            try {
                // Parse Ref: GC_DEP_105_... hoặc GC_FIN_105_...
                String[] parts = vnp_TxnRef.split("_");
                String type;
                Long requestId;

                if (vnp_TxnRef.contains("_FIN_")) {
                    type = "FINALIZE";
                    requestId = Long.parseLong(parts[2]); // GC_FIN_105 -> index 2
                } else if (vnp_TxnRef.contains("_DEP_")) {
                    type = "DEPOSIT";
                    requestId = Long.parseLong(parts[2]); // GC_DEP_105 -> index 2
                } else {
                    // Fallback cho code cũ: GC_105 -> index 1
                    type = "DEPOSIT";
                    requestId = Long.parseLong(parts[1]);
                }

                GroupCoachingRequest coachingRequest = requestRepository.findById(requestId)
                        .orElseThrow(() -> new RuntimeException("Request not found ID: " + requestId));

                // CASE A: CỌC
                if ("DEPOSIT".equals(type) && "PENDING_DEPOSIT".equals(coachingRequest.getStatus())) {
                    coachingRequest.setStatus("DEPOSITED_WAITING");
                    coachingRequest.setDepositTransactionId(txn.getId());
                    log.info("Request {} updated to DEPOSITED_WAITING", requestId);
                }

                // CASE B: THANH TOÁN NỐT
                else if ("FINALIZE".equals(type) && "MATCHED".equals(coachingRequest.getStatus())) {
                    coachingRequest.setStatus("CONFIRMED");
                    // TODO: Gọi Enrollment Service nếu cần
                    log.info("Request {} updated to CONFIRMED", requestId);
                }

                requestRepository.save(coachingRequest);

            } catch (Exception e) {
                log.error("Error updating status logic: {}", e.getMessage());
            }

            return buildRedirectUrl(frontendUrl + "/group-coaching/payment-result", "Success", txn.getId());

        } else {
            // === THẤT BẠI ===
            log.warn("Payment Failed: {}", vnp_TxnRef);
            txn.setStatus(TransactionStatus.FAILED);
            txn.setTransactionNo(vnp_TransactionNo);
            paymentRepository.save(txn);
            return buildRedirectUrl(frontendUrl + "/group-coaching/payment-result", "Failed", null);
        }
    }

    private String buildRedirectUrl(String baseUrl, String status, Long txnId) {
        StringBuilder url = new StringBuilder(baseUrl);
        url.append("?status=").append(status);
        if (txnId != null) {
            url.append("&transactionId=").append(txnId);
        }
        return url.toString();
    }
}