package org.example.goalinproject.lecturer_profiles.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    @Value("${app.upload.dir}")
    private String uploadDir;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        // 1. Validate Dung lượng (Max 5MB)
        if (file.getSize() > MAX_FILE_SIZE) {
            return ResponseEntity.badRequest().body(Map.of("message", "File quá lớn! Tối đa 5MB."));
        }

        // 2. Validate Loại file (Cấm JSON)
        String safeFileName = file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
        String fileName = UUID.randomUUID() + "_" + safeFileName;
        String contentType = file.getContentType();

        if (fileName != null && fileName.toLowerCase().endsWith(".json")) {
            return ResponseEntity.badRequest().body(Map.of("message", "Không được upload file JSON!"));
        }
        if (contentType != null && (contentType.equals("application/json") || contentType.contains("json"))) {
            return ResponseEntity.badRequest().body(Map.of("message", "Không được upload file JSON!"));
        }

        // ✅ LƯU FILE VÀO ĐÚNG ĐƯỜNG DẪN CỨNG
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Tạo tên file
        String originalName = file.getOriginalFilename();
        // Lấy đuôi file an toàn hơn
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }

        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        String fileUrl = "http://localhost:8080/api/v1/uploads/" + fileName;

        return ResponseEntity.ok(Map.of("url", fileUrl));
    }
}
