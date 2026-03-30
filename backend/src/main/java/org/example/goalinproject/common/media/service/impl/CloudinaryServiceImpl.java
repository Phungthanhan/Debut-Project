package org.example.goalinproject.common.media.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.media.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@Slf4j
public class CloudinaryServiceImpl implements FileStorageService {

    private final Cloudinary cloudinary;

    // Tự động tiêm (inject) các key cấu hình từ application.properties vào đây
    public CloudinaryServiceImpl(
            @Value("${app.storage.cloudinary.cloud-name}") String cloudName,
            @Value("${app.storage.cloudinary.api-key}") String apiKey,
            @Value("${app.storage.cloudinary.api-secret}") String apiSecret) {

        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true // Ép dùng HTTPs cho bảo mật
        ));
    }

    @Override
    public String uploadFile(MultipartFile file, String folderName) {
        try {
            // Cấu hình các tham số khi đẩy lên Cloudinary
            Map<String, Object> uploadParams = ObjectUtils.asMap(
                    "folder", folderName,
                    "resource_type", "auto" // Tự động nhận diện đây là ảnh, video hay file PDF
            );

            // Thực hiện upload (chuyển MultipartFile thành mảng byte để đẩy đi)
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(), uploadParams);

            // Lấy đường dẫn URL an toàn (HTTPS) trả về cho Frontend
            return uploadResult.get("secure_url").toString();

        } catch (IOException e) {
            // Bắn lỗi ra để Controller bắt được và trả về HTTP 500 cho Frontend
            throw new RuntimeException("Lỗi I/O khi đọc file: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi không xác định khi tải file lên Cloudinary: " + e.getMessage(), e);
        }
    }
    @Override
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.trim().isEmpty()) {
            return; // URL rỗng thì bỏ qua
        }

        try {
            // VD URL: https://res.cloudinary.com/drwxp3nsa/image/upload/v1234/goalin_general/avt.jpg
            String publicId = extractPublicId(fileUrl);

            if (publicId != null) {
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
                log.info("🗑️ Đã xóa file trên Cloudinary: {}", publicId);
            }
        } catch (Exception e) {
            log.error("❌ Lỗi khi xóa file trên Cloudinary (URL: {}): {}", fileUrl, e.getMessage());
            // Hàm xóa thường không throw Exception để tránh làm gián đoạn luồng chính (như lúc xóa user)
        }
    }

    // Hàm phụ trợ: Tách public_id từ URL của Cloudinary
    private String extractPublicId(String fileUrl) {
        try {
            // Cắt chuỗi từ "/upload/" trở đi
            int uploadIndex = fileUrl.indexOf("/upload/");
            if (uploadIndex == -1) return null;

            String pathAfterUpload = fileUrl.substring(uploadIndex + 8);

            // Cắt bỏ phần version (vd: v1712345678/) nếu có
            if (pathAfterUpload.matches("v\\d+/.*")) {
                pathAfterUpload = pathAfterUpload.substring(pathAfterUpload.indexOf("/") + 1);
            }

            // Cắt bỏ phần đuôi mở rộng (vd: .jpg, .png)
            int lastDotIndex = pathAfterUpload.lastIndexOf(".");
            if (lastDotIndex != -1) {
                return pathAfterUpload.substring(0, lastDotIndex);
            }
            return pathAfterUpload;
        } catch (Exception e) {
            return null;
        }
    }
}
