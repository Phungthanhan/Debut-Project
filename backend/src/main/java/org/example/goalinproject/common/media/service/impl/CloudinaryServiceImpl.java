package org.example.goalinproject.common.media.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.example.goalinproject.common.media.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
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
    public String uploadFile(byte[] fileBytes, String folderName, String fileName) {
        try {
            Map<String, Object> uploadParams = ObjectUtils.asMap(
                    "folder", folderName,
                    "resource_type", "auto",
                    "public_id", fileName // Đặt tên file cụ thể
            );

            // Cloudinary hỗ trợ upload thẳng mảng byte cực kỳ mượt!
            Map uploadResult = cloudinary.uploader().upload(fileBytes, uploadParams);
            return uploadResult.get("secure_url").toString();

        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi tải mảng byte lên Cloudinary: " + e.getMessage(), e);
        }
    }
}
