package org.example.goalinproject.common.constant;

public class LmsPermissions {
    // QUẢN LÝ KHÓA HỌC (ADMIN/MANAGER)
    public static final String LMS_COURSE_VIEW   = "LMS_COURSE_VIEW";   // Xem danh sách khóa học, bài giảng, quiz
    public static final String LMS_COURSE_UPDATE = "LMS_COURSE_UPDATE"; // Thêm, sửa, xóa khóa học, bài giảng, bài thi

    // 🌟 QUẢN LÝ NGÂN HÀNG CÂU HỎI (MODULE 6)
    public static final String LMS_QUESTION_VIEW   = "LMS_QUESTION_VIEW";   // Xem kho câu hỏi
    public static final String LMS_QUESTION_CREATE = "LMS_QUESTION_CREATE"; // Thêm/Sửa câu hỏi trong kho

    // 🌟 QUẢN LÝ HỎI ĐÁP (Q&A)
    public static final String LMS_QA_MANAGE = "LMS_QA_MANAGE"; // Xem và trả lời các câu hỏi Hỏi đáp của học viên
}