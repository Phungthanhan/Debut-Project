package org.example.goalinproject.common.notification.utils;

import java.util.HashMap;
import java.util.Map;

public class SmartTemplateMapper {

    /**
     * Chuyển đổi dữ liệu thô (Raw Data) thành bộ Shortcode Tiếng Việt chuẩn hóa
     * để tương thích 100% với Template Brevo của Khách hàng.
     */
    public static Map<String, Object> mapToBrevoShortcodes(Map<String, Object> rawParams) {
        if (rawParams == null) return new HashMap<>();

        Map<String, Object> mappedParams = new HashMap<>();

        // 1. Map các biến CƠ BẢN (Gần như template nào cũng có)
        mappedParams.put("TEN_NGUOI_NHAN", getOrDefault(rawParams, "recipientName", "Bạn"));
        mappedParams.put("NOI_DUNG", getOrDefault(rawParams, "mainMessage", "Bạn có một thông báo mới từ hệ thống."));

        // 2. Map các biến liên quan đến THƯ MỜI / NHẮC LỊCH
        if (rawParams.containsKey("inviteContent")) {
            mappedParams.put("NOI_DUNG", rawParams.get("inviteContent"));
        }
        if (rawParams.containsKey("deadline")) {
            mappedParams.put("THOI_HAN", rawParams.get("deadline"));
        }

        // 3. Map các biến NÚT BẤM / LINK
        if (rawParams.containsKey("actionUrl")) {
            mappedParams.put("LINK_XAC_NHAN", rawParams.get("actionUrl"));
            mappedParams.put("LINK_CHI_TIET", rawParams.get("actionUrl"));
        }
        if (rawParams.containsKey("buttonUrl")) {
            mappedParams.put("LINK_XAC_NHAN", rawParams.get("buttonUrl"));
            mappedParams.put("LINK_CHI_TIET", rawParams.get("buttonUrl"));
        }

        // 4. Map các biến TÀI KHOẢN / BẢO MẬT
        if (rawParams.containsKey("loginEmail")) {
            mappedParams.put("EMAIL_DANG_NHAP", rawParams.get("loginEmail"));
        }
        if (rawParams.containsKey("rawPassword")) {
            mappedParams.put("MAT_KHAU", rawParams.get("rawPassword"));
        }

        // 5. Map các biến MARKETING / HOA HỒNG
        if (rawParams.containsKey("promoCode")) {
            mappedParams.put("MA_GIOI_THIEU", rawParams.get("promoCode"));
        }
        if (rawParams.containsKey("promoDescription")) {
            mappedParams.put("MO_TA_UU_DAI", rawParams.get("promoDescription"));
        }

        // 6. Giữ lại toàn bộ raw params gốc để dự phòng (Fallback)
        // Đề phòng sau này có biến mới chưa kịp khai báo ở trên thì vẫn gọi được.
        mappedParams.putAll(rawParams);

        return mappedParams;
    }

    private static Object getOrDefault(Map<String, Object> map, String key, Object defaultValue) {
        return map.containsKey(key) && map.get(key) != null ? map.get(key) : defaultValue;
    }
}