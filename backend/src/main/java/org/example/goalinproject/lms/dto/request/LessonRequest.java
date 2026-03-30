package org.example.goalinproject.lms.dto.request;
import lombok.Data;
import org.example.goalinproject.lms.enums.LessonType;
@Data
public class LessonRequest {
    private String title;
    private LessonType type;

    // Nếu là YOUTUBE hoặc PDF thì điền link vào đây
    private String url;

    // Nếu là ARTICLE thì Admin gõ chữ, chèn ảnh, lưu mã HTML vào đây
    private String content;

    private Integer orderIndex;
}