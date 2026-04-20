package org.example.goalinproject.coaching_group.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OpenClassRequest {

    // 🔥 THÊM MỚI: Nhận title từ Frontend
    @JsonProperty("title")
    private String title;

    @JsonProperty("blueprintId")
    private Long blueprintId;

    @JsonProperty("coachId")
    private Long coachId;

    @JsonProperty("timeSlot")
    // 🔥 BẮT BUỘC PHẢI CÓ 'ss' VÌ VUE ĐANG GỬI XUỐNG CHUỖI CÓ CHỨA GIÂY (:00)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")// Đã đổi format để khớp với input type="datetime-local" của Vue
    private LocalDateTime timeSlot;

    // 🔥 FIX: Mapping đúng với tên biến 'capacity' từ Frontend truyền xuống
    @JsonProperty("capacity")
    private Integer maxSize;

    @JsonProperty("minSize")
    private Integer minSize;

    // 🔥 THÊM MỚI: Nhận status khi Admin muốn Edit lớp
    @JsonProperty("status")
    private String status;

    private Long operatorId; // Thêm trường này

    private String meetingUrl;

    private String googleEventId;
}