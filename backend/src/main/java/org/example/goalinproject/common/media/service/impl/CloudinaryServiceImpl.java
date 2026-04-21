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
            // 1. Lấy tên gốc của file (VD: "Mau_Import_Cau_Hoi.xlsx")
            String originalFilename = file.getOriginalFilename();

            // 2. Tách phần tên và phần đuôi file
            String nameWithoutExt = "file_goalin";
            String extension = "";

            if (originalFilename != null && originalFilename.contains(".")) {
                nameWithoutExt = originalFilename.substring(0, originalFilename.lastIndexOf('.'));
                extension = originalFilename.substring(originalFilename.lastIndexOf('.')); // Lấy phần ".xlsx"
            }

            // 3. Tạo tên mới độc nhất: Tên_Gốc + Timestamp + Đuôi_File
            String uniqueFilename = nameWithoutExt + "_" + System.currentTimeMillis() + extension;

            // 4. Cấu hình các tham số khi đẩy lên Cloudinary
            Map<String, Object> uploadParams = ObjectUtils.asMap(
                    "folder", folderName,
                    "resource_type", "auto",
                    "public_id", uniqueFilename // TRUYỀN TÊN CÓ ĐẦY ĐỦ ĐUÔI FILE VÀO ĐÂY
            );

            // 5. Thực hiện upload
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(), uploadParams);

            // 6. Lấy đường dẫn URL an toàn trả về cho Frontend
            return uploadResult.get("secure_url").toString();

        } catch (IOException e) {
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
