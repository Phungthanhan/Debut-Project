package org.example.goalinproject.customer_relationship_management.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.customer_relationship_management.service.CrmTrackingService;
import org.example.goalinproject.customer_relationship_management.service.impl.CrmSubscriptionServiceImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/public") // Đổi sang path public
@RequiredArgsConstructor

public class CrmPublicTrackingController {

    private final CrmTrackingService trackingService;
    private final CrmSubscriptionServiceImpl subscriptionService;

    /**
     * 1. Tracking Email Open (Trả về ảnh GIF trong suốt 1x1 pixel)
     * Thẻ <img> trong email sẽ gọi vào đây: <img src=".../track/open/123.gif">
     */
    @GetMapping(value = "/track/open/{interactionId}.gif", produces = MediaType.IMAGE_GIF_VALUE)
    public ResponseEntity<byte[]> trackOpen(@PathVariable Long interactionId, HttpServletRequest request) {
        // Thu thập thêm thông tin thiết bị (Tùy chọn)
        String userAgent = request.getHeader("User-Agent");
        String ipAddress = request.getRemoteAddr();

        byte[] transparentGif = trackingService.recordEmailOpen(interactionId, userAgent, ipAddress);

        // Set header vô hiệu hóa cache để lần mở mail sau vẫn bắn request về server
        HttpHeaders headers = new HttpHeaders();
        headers.setCacheControl("no-cache, no-store, must-revalidate");
        headers.setPragma("no-cache");
        headers.setExpires(0L);

        return new ResponseEntity<>(transparentGif, headers, HttpStatus.OK);
    }

    /**
     * 2. Tracking Link Click (Bọc Link và Redirect)
     * Khách click link -> Bay vào server -> Ghi nhận -> Đá sang link đích
     */
    @GetMapping("/track/click/{interactionId}")
    public ResponseEntity<Void> trackClick(
            @PathVariable Long interactionId,
            @RequestParam("url") String targetUrl,
            HttpServletRequest request) {

        String userAgent = request.getHeader("User-Agent");
        String ipAddress = request.getRemoteAddr();

        // Ghi nhận Click xuống DB
        trackingService.recordEmailClick(interactionId, targetUrl, userAgent, ipAddress);

        // Đá redirect 302 về trang đích cực nhanh
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(targetUrl));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    /**
     * 3. Webhook: Nhận phản hồi trạng thái từ Zalo ZNS
     */
    @PostMapping("/webhooks/zalo/delivery")
    public ResponseEntity<String> handleZaloWebhook(@RequestBody Map<String, Object> payload) {
        log.info("Zalo Webhook Received: {}", payload);
        trackingService.processZaloWebhook(payload);
        return ResponseEntity.ok("OK"); // Zalo bắt buộc phải trả về 200 OK nhanh nhất có thể
    }

    /**
     * 4. Webhook: Nhận phản hồi trạng thái từ Email Provider (Brevo/Sendgrid)
     */
    @PostMapping("/email/tracking-events")
    public ResponseEntity<String> handleEmailWebhook(@RequestBody Map<String, Object> payload) {
        log.info("Email Webhook Received: {}", payload);
        trackingService.processEmailWebhook(payload);
        return ResponseEntity.ok("OK");
    }

    @GetMapping(value = "/unsubscribe", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> handleUnsubscribe(
            @RequestParam("leadId") Long leadId,
            @RequestParam("token") String token) {

        boolean success = subscriptionService.unsubscribePublic(leadId, token);

        String htmlResponse;
        if (success) {
            htmlResponse = """
                <html>
                <body style='font-family: Arial; text-align: center; padding-top: 50px;'>
                    <h2 style='color: #10b981;'>Hủy đăng ký thành công!</h2>
                    <p style='color: #475569;'>Bạn đã được xóa khỏi danh sách nhận email tự động của Goalin.</p>
                    <p style='color: #94a3b8; font-size: 12px;'>Bạn có thể đóng trang này.</p>
                </body>
                </html>
                """;
        } else {
            htmlResponse = """
                <html>
                <body style='font-family: Arial; text-align: center; padding-top: 50px;'>
                    <h2 style='color: #ef4444;'>Liên kết không hợp lệ</h2>
                    <p style='color: #475569;'>Đường dẫn đã hết hạn hoặc không chính xác.</p>
                </body>
                </html>
                """;
        }

        return ResponseEntity.ok(htmlResponse);
    }
}
