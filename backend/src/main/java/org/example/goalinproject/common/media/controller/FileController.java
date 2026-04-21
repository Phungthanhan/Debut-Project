package org.example.goalinproject.common.media.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.media.service.FileStorageService;
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@RestController("commonFileController")
@RequestMapping("/files") // Đường dẫn chung cho toàn bộ hệ thống
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    // Danh sách các loại file (MIME type) được phép tải lên
    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
            "image/jpeg",
            "image/png",
            "image/webp",
            "application/pdf",
            "application/msword", // .doc
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document", // .docx
            "application/vnd.ms-excel", // .xls
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", // .xlsx
            "application/vnd.ms-powerpoint", // .ppt
            "application/vnd.openxmlformats-officedocument.presentationml.presentation", // .pptx
            "application/zip", // .zip
            "application/x-zip-compressed", // .zip (Windows)
            "application/vnd.rar", // .rar
            "application/x-rar-compressed" // .rar
    );

    @PostMapping("/upload")
    public ApiResponse<String> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "goalin_general") String folder) {

        try {
            // 1. Kiểm tra file có rỗng không
            if (file.isEmpty()) {
                throw new IllegalArgumentException("File tải lên không được để trống!");
            }

            // 2. Kiểm tra định dạng file (MIME type)
            String contentType = file.getContentType();
            if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
                throw new IllegalArgumentException("Định dạng file không được hỗ trợ! Vui lòng tải lên ảnh, PDF, Word, Excel, PowerPoint hoặc file nén (ZIP/RAR).");
            }

            // 3. Đẩy file lên Cloudinary và lấy về URL
            String fileUrl = fileStorageService.uploadFile(file, folder);

            return ApiResponse.success(fileUrl);

        } catch (IllegalArgumentException e) {
            // Lỗi do người dùng gửi file sai
            throw new RuntimeException(e.getMessage());
        } catch (Exception e) {
            // Lỗi từ hệ thống / Cloudinary
            throw new RuntimeException("Lỗi khi tải file lên hệ thống: " + e.getMessage());
        }
    }
}