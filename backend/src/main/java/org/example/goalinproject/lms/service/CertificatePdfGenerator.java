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

                        contentStream.beginText();
                        contentStream.setFont(loadedFonts.get(fontName), field.getFontSize());
                        contentStream.newLineAtOffset(field.getX(), field.getY());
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