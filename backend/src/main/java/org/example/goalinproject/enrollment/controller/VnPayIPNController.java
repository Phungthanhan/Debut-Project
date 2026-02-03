package org.example.goalinproject.enrollment.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.enrollment.service.EnrollmentService;
import org.example.goalinproject.enrollment.model.response.VnPayIpnResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments/vnpay-ipn")
@RequiredArgsConstructor
public class VnPayIPNController {

    private final EnrollmentService enrollmentService;

    // API này dành cho Server VNPAY gọi (Không phải Frontend gọi)
    @GetMapping
    public VnPayIpnResponse handleIPN(HttpServletRequest request) {
        return enrollmentService.processVnPayIPN(request);
    }
}