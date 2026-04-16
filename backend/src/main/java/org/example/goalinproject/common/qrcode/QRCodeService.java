package org.example.goalinproject.common.qrcode;

public interface QRCodeService {
    /**
     * Tạo mã QR và trả về dưới dạng chuỗi Base64
     * @param text Nội dung cần mã hóa (URL, Text...)
     * @param width Chiều rộng ảnh
     * @param height Chiều cao ảnh
     * @return Chuỗi Base64 của ảnh PNG
     */
    String generateQRCode(String text, int width, int height);
}
