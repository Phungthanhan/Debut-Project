package org.example.goalinproject.e_contract.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.example.goalinproject.e_contract.service.PdfEngineService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PdfEngineServiceImpl implements PdfEngineService {

    private final ObjectMapper objectMapper;

    @Override
    public byte[] signDocument(byte[] blankPdfBytes, String base64Signature, String mappingJson, Map<String, String> userData) {
        try (PDDocument document = PDDocument.load(blankPdfBytes);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            JsonNode config = objectMapper.readTree(mappingJson);
            InputStream fontStream = new ClassPathResource("fonts/arial.ttf").getInputStream();
            PDType0Font font = PDType0Font.load(document, fontStream);

            int totalPages = document.getNumberOfPages();

            // 1. IN CHỮ (TÊN, CCCD)
            if (config.has("texts")) {
                for (JsonNode textNode : config.get("texts")) {
                    String fieldKey = textNode.get("field").asText();
                    if (userData.containsKey(fieldKey)) {
                        int targetPage = textNode.get("page").asInt();
                        targetPage = validatePage(targetPage, totalPages);

                        float x = (float) textNode.get("x").asDouble();
                        float y = (float) textNode.get("y").asDouble();
                        float fontSize = (float) textNode.get("fontSize").asDouble();

                        PDPage page = document.getPage(targetPage - 1);
                        try (PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                            contentStream.beginText();
                            contentStream.setFont(font, fontSize);
                            contentStream.newLineAtOffset(x, y);
                            contentStream.showText(userData.get(fieldKey));
                            contentStream.endText();
                        }
                    }
                }
            }

            // ==========================================
            // 2. ĐÓNG DẤU CHỮ KÝ (HỖ TRỢ MULTI-SIGNATURE)
            // ==========================================
            List<JsonNode> signatureNodes = new ArrayList<>();
            // Hỗ trợ cả chuẩn mới (mảng signatures) và chuẩn cũ (1 object signature)
            if (config.has("signatures")) {
                config.get("signatures").forEach(signatureNodes::add);
            } else if (config.has("signature")) {
                signatureNodes.add(config.get("signature"));
            }

            if (!signatureNodes.isEmpty() && base64Signature != null && !base64Signature.isEmpty()) {
                String cleanBase64 = base64Signature.contains(",") ? base64Signature.split(",")[1] : base64Signature;
                byte[] imageBytes = Base64.getDecoder().decode(cleanBase64);
                PDImageXObject pdImage = PDImageXObject.createFromByteArray(document, imageBytes, "signature");

                // Lặp qua tất cả các điểm ký Admin đã tạo để cộp dấu
                for (JsonNode sigNode : signatureNodes) {
                    int targetPage = sigNode.get("page").asInt();
                    targetPage = validatePage(targetPage, totalPages);

                    float x = (float) sigNode.get("x").asDouble();
                    float y = (float) sigNode.get("y").asDouble();
                    float width = (float) sigNode.get("width").asDouble();
                    float height = (float) sigNode.get("height").asDouble();

                    PDPage page = document.getPage(targetPage - 1);
                    try (PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
                        contentStream.drawImage(pdImage, x, y, width, height);
                    }
                }
            }

            document.save(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            log.error("Lỗi đóng dấu PDF: ", e);
            throw new RuntimeException("Không thể xử lý file Hợp đồng. Vui lòng thử lại sau.");
        }
    }

    private int validatePage(int requestedPage, int totalPages) {
        if (requestedPage > totalPages) return totalPages;
        if (requestedPage < 1) return 1;
        return requestedPage;
    }
}