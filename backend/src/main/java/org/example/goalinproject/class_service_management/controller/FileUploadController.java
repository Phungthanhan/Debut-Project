package org.example.goalinproject.class_service_management.controller;


import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class FileUploadController {

    private static final String UPLOAD_DIR = "uploads"; // Tên thư mục lưu ảnh

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            // 1. Tạo thư mục uploads nếu chưa có
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 2. Sinh tên file ngẫu nhiên để tránh trùng (vd: a1b2-c3d4.jpg)
            String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
            String fileExtension = "";
            int i = originalFileName.lastIndexOf('.');
            if (i > 0) {
                fileExtension = originalFileName.substring(i); // Lấy đuôi .jpg, .png
            }
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

            // 3. Lưu file vào ổ cứng
            Path filePath = uploadPath.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // 4. Trả về đường dẫn URL để Frontend hiển thị
            // URL sẽ là: http://localhost:8080/uploads/ten-file.jpg
            String fileUrl = "http://localhost:8080/" + UPLOAD_DIR + "/" + uniqueFileName;

            return ResponseEntity.ok(ApiResponse.builder()
                    .result(fileUrl)
                    .message("Upload thành công")
                    .build());

        } catch (IOException e) {
            return ResponseEntity.badRequest().body(ApiResponse.builder()
                    .code(500)
                    .message("Lỗi upload: " + e.getMessage())
                    .build());
        }
    }
}
