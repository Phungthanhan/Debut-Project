package org.example.goalinproject.customer_relationship_management.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.notification.email.CrmTemplateService; // Đã trỏ đúng về Interface mới
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/crm/templates")
@RequiredArgsConstructor
public class CrmTemplateController {

    private final CrmTemplateService crmTemplateService;

    // 1. Lấy danh sách đổ ra giao diện
    @GetMapping
    public ResponseEntity<?> getAllTemplates() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "Success");
        response.put("data", crmTemplateService.getAllTemplatesFromDb());
        return ResponseEntity.ok(response);
    }

    // 2. Nút "Đồng bộ từ Brevo ngay"
    @PostMapping("/sync")
    public ResponseEntity<?> syncWithBrevo() {
        var syncedData = crmTemplateService.syncTemplatesFromBrevo();

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "Đồng bộ thành công " + syncedData.size() + " mẫu!");
        response.put("data", syncedData);

        return ResponseEntity.ok(response);
    }
}