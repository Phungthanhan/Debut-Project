package org.example.goalinproject.enrollment.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.class_service_management.service.CoachingService;
import org.example.goalinproject.disc.test.service.PaymentService;
import org.example.goalinproject.enrollment.service.EnrollmentService;
import org.example.goalinproject.enrollment.dto.response.VnPayIpnResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/payments/vnpay-ipn")
@RequiredArgsConstructor
public class VnPayIPNController {

    private final EnrollmentService enrollmentService;
    private final PaymentService paymentService;
    private final CoachingService coachingService;

    // API này dành cho Server VNPAY gọi (Không phải Frontend gọi)
    @GetMapping
    public VnPayIpnResponse handleGlobalIPN(HttpServletRequest request) {
        String txnRef = request.getParameter("vnp_TxnRef");

        log.info("Nhận IPN từ VNPAY với TxnRef: {}", txnRef);

        if (txnRef == null) {
            return new VnPayIpnResponse("99", "Unknown Transaction Ref");
        }

        // 2. Phân luồng xử lý (Routing)
        if (txnRef.startsWith("ORD-")) {
            return enrollmentService.processVnPayIPN(request);

        } else if (txnRef.startsWith("DISC-") || txnRef.startsWith("DISC_")) {
            return paymentService.processDiscIpn(request);

        } else if (txnRef.startsWith("COACHING_")) {
            return coachingService.processVnPayIPN(request);

        } else {
            // Không nhận diện được mã đơn hàng
            return new VnPayIpnResponse("01", "Order not found (Unknown Prefix)");
        }
    }
}