package org.example.goalinproject.common.qrcode;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.Base64;

@Service
@Slf4j
public class QRCodeServiceImpl implements QRCodeService {

    @Override
    public String generateQRCode(String text, int width, int height) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            // Tạo ma trận bit cho QR Code
            BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

            // Ghi dữ liệu ảnh ra Stream
            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);

            byte[] pngData = pngOutputStream.toByteArray();

            // Chuyển sang Base64
            return Base64.getEncoder().encodeToString(pngData);

        } catch (Exception e) {
            log.error("Failed to generate QR Code for text: {}", text, e);
            // Có thể return null hoặc throw custom exception tùy bạn
            return null;
        }
    }
}
