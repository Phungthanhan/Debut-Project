package org.example.goalinproject.lms.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.example.goalinproject.lms.dto.request.CertificateFieldDto;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CertificatePdfGenerator {

    private final ObjectMapper objectMapper;

    // 🔥 ĐÃ FIX: Khớp 100% với kích thước div 842px trên Frontend của sếp
    private static final float UI_CANVAS_WIDTH = 842f;

    public byte[] generateDynamicPdf(String templateUrl, String configJson, Map<String, String> dataMap) {
        if (configJson == null || configJson.isEmpty()) {
            throw new RuntimeException("Cấu hình tọa độ không tồn tại.");
        }

        InputStream pdfStream;
        try {
            if (templateUrl != null && !templateUrl.isEmpty()) {
                pdfStream = new URL(templateUrl).openStream();
            } else {
                pdfStream = new ClassPathResource("templates/blank_certificate.pdf").getInputStream();
            }
        } catch (Exception e) {
            log.error("Lỗi đọc phôi PDF", e);
            throw new RuntimeException("Không thể đọc phôi chứng chỉ.");
        }

        try (PDDocument document = PDDocument.load(pdfStream);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            PDPage page = document.getPage(0);

            // Lấy kích thước thực tế của file PDF
            float pdfWidth = page.getMediaBox().getWidth();

            // Tính hệ số Scale (Phòng trường hợp phôi PDF thật to hơn hoặc nhỏ hơn 842px)
            float scale = pdfWidth / UI_CANVAS_WIDTH;

            List<CertificateFieldDto> fields = objectMapper.readValue(configJson, new TypeReference<>() {});
            Map<String, PDType0Font> loadedFonts = new HashMap<>();

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                for (CertificateFieldDto field : fields) {
                    String textToPrint = dataMap.get(field.getType());

                    if (textToPrint != null && !textToPrint.isEmpty()) {
                        String fontName = (field.getFontName() != null && !field.getFontName().isEmpty())
                                ? field.getFontName() : "arial.ttf";

                        if (!loadedFonts.containsKey(fontName)) {
                            try {
                                InputStream fontIs = new ClassPathResource("fonts/" + fontName).getInputStream();
                                loadedFonts.put(fontName, PDType0Font.load(document, fontIs));
                            } catch (Exception e) {
                                log.warn("Không tìm thấy font {}, dùng arial thay thế", fontName);
                                InputStream defIs = new ClassPathResource("fonts/arial.ttf").getInputStream();
                                loadedFonts.put(fontName, PDType0Font.load(document, defIs));
                            }
                        }

                        PDType0Font font = loadedFonts.get(fontName);

                        // 1. Phóng to Font chữ theo tỷ lệ thật
                        float actualFontSize = field.getFontSize() * scale;

                        // 2. 🔥 ĐÃ FIX BỆNH LỘN NGƯỢC:
                        // Vì Frontend dùng CSS `bottom: y`, PDFBox cũng tính từ Dưới lên Trên.
                        // Nên ta CHỈ CẦN NHÂN TỶ LỆ, KHÔNG ĐƯỢC LẤY pdfHeight TRỪ ĐI NỮA!
                        // (+ actualFontSize * 0.2f) là mẹo nhỏ để bù trừ đường chân chữ (baseline) cho khớp web
                        // 🌟 THÊM ĐOẠN NÀY VÀO: THUẬT TOÁN ĐO BASELINE CHUẨN XÁC TỪ FONT
                        float fontDescent = (font.getFontDescriptor().getDescent() / 1000.0f) * actualFontSize;
                        // Do descent mang giá trị âm (ví dụ: -200), nên trừ đi sẽ thành cộng (Đẩy chữ lên đúng đường Baseline)
                        float actualY = (field.getY() * scale) - fontDescent;

                        // 3. CĂN GIỮA THEO CHIỀU NGANG (GIỮ NGUYÊN BỞI NÓ ĐÃ RẤT CHUẨN)
                        float actualX = field.getX() * scale;
                        float textWidth = font.getStringWidth(textToPrint) / 1000.0f * actualFontSize;

                        if (field.getWidth() != null && field.getWidth() > 0) {
                            float boxWidthScaled = field.getWidth() * scale;
                            // Đẩy chữ vào giữa hộp
                            actualX = actualX + (boxWidthScaled - textWidth) / 2;
                        } else {
                            actualX = actualX - (textWidth / 2);
                        }

                        // NGĂN CHẶN CHỮ BỊ BAY RÌA (Lưới an toàn)
                        if (actualX < 0) actualX = 10f;

                        contentStream.beginText();
                        contentStream.setFont(font, actualFontSize);
                        contentStream.newLineAtOffset(actualX, actualY);
                        contentStream.showText(textToPrint);
                        contentStream.endText();
                    }
                }
            }

            document.save(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            log.error("Lỗi sinh PDF: ", e);
            throw new RuntimeException("Lỗi hệ thống khi tạo file PDF.");
        }
    }
}