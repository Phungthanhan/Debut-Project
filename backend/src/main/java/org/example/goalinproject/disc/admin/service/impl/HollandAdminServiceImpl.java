package org.example.goalinproject.disc.admin.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.disc.admin.dto.request.CreateHollandQuestionRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateHollandQuestionRequest;
import org.example.goalinproject.disc.admin.dto.response.HollandQuestionResponse;
import org.example.goalinproject.disc.admin.dto.response.ImportHollandResponse;
import org.example.goalinproject.disc.admin.service.HollandAdminService;
import org.example.goalinproject.entity.HollandQuestion;
import org.example.goalinproject.repository.HollandQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class HollandAdminServiceImpl implements HollandAdminService {

    private final HollandQuestionRepository hollandQuestionRepository;
    private final AuditlogService auditlogService;

    @Override
    @Transactional
    public HollandQuestionResponse createQuestion(Long currentUserId, CreateHollandQuestionRequest request) {

        // 1. Khởi tạo Entity
        HollandQuestion question = new HollandQuestion();
        question.setContent(request.getContent());
        question.setRiasecCategory(request.getRiasecCategory().toUpperCase()); // Format chuẩn
        question.setIsActive(true);
        question.setCreatedAt(Instant.now());

        // 2. Lưu vào Database
        HollandQuestion savedQuestion = hollandQuestionRepository.save(question);

        // 3. Ghi Audit Log (Giữ nguyên chuẩn bảo mật hệ thống của bạn)
        auditlogService.logAction(currentUserId, "CREATE_HOLLAND_QUESTION", "HollandQuestion", savedQuestion.getId(), null, savedQuestion);

        // 4. Map Entity sang DTO trả về
        return HollandQuestionResponse.builder()
                .id(savedQuestion.getId())
                .content(savedQuestion.getContent())
                .riasecCategory(savedQuestion.getRiasecCategory())
                .isActive(savedQuestion.getIsActive())
                .createdAt(savedQuestion.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public HollandQuestionResponse updateQuestion(Long currentUserId, Long questionId, UpdateHollandQuestionRequest request) {

        // 1. Tìm câu hỏi trong DB
        HollandQuestion question = hollandQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy câu hỏi Holland với ID: " + questionId));
        // Tùy chỉnh thành AppException(ErrorCode...) theo chuẩn project của bạn

        // Snapshot giá trị cũ để ghi log (Tùy chọn)
        String oldVal = String.format("Content: %s, Category: %s, Active: %s",
                question.getContent(), question.getRiasecCategory(), question.getIsActive());

        // 2. Cập nhật các trường có dữ liệu gửi lên (Partial Update)
        if (request.getContent() != null && !request.getContent().isBlank()) {
            question.setContent(request.getContent());
        }

        if (request.getRiasecCategory() != null && !request.getRiasecCategory().isBlank()) {
            question.setRiasecCategory(request.getRiasecCategory().toUpperCase());
        }

        if (request.getIsActive() != null) {
            question.setIsActive(request.getIsActive());
        }

        // 3. Lưu vào Database
        HollandQuestion updatedQuestion = hollandQuestionRepository.save(question);

        // 4. Ghi Audit Log
        auditlogService.logAction(currentUserId, "UPDATE_HOLLAND_QUESTION", "HollandQuestion", updatedQuestion.getId(), oldVal, updatedQuestion);

        // 5. Trả về DTO
        return HollandQuestionResponse.builder()
                .id(updatedQuestion.getId())
                .content(updatedQuestion.getContent())
                .riasecCategory(updatedQuestion.getRiasecCategory())
                .isActive(updatedQuestion.getIsActive())
                .createdAt(updatedQuestion.getCreatedAt())
                .build();
    }

    @Override
    public List<HollandQuestionResponse> getAllQuestions() {
        // 1. Lấy danh sách từ DB (đã sắp xếp)
        List<HollandQuestion> questions = hollandQuestionRepository.findAllByOrderByIdAsc();

        // 2. Map Entity -> DTO Response
        return questions.stream()
                .map(q -> HollandQuestionResponse.builder()
                        .id(q.getId())
                        .content(q.getContent())
                        .riasecCategory(q.getRiasecCategory())
                        .isActive(q.getIsActive())
                        .createdAt(q.getCreatedAt())
                        .build())
                .toList(); // Dùng .collect(Collectors.toList()) nếu dùng Java 11-15
    }
    @Override
    public byte[] generateExcelTemplate() {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Template_Holland");

            // Tạo header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            // Row 0: Headers
            Row headerRow = sheet.createRow(0);
            String[] headers = {"STT", "Nội dung câu hỏi (*)", "Nhóm RIASEC (R,I,A,S,E,C) (*)", "Trạng thái (Bật/Tắt)"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Row 1: Sample Data
            Row sampleRow = sheet.createRow(1);
            sampleRow.createCell(0).setCellValue(1);
            sampleRow.createCell(1).setCellValue("Tôi thích làm việc với máy móc và thiết bị công nghệ.");
            sampleRow.createCell(2).setCellValue("R");
            sampleRow.createCell(3).setCellValue("Bật");

            // Tự động căn chỉnh độ rộng cột
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            log.error("Lỗi khi tạo file excel mẫu", e);
            throw new RuntimeException("Không thể tạo file Excel mẫu");
        }
    }

    @Override
    @Transactional
    public ImportHollandResponse importExcel(Long currentUserId, MultipartFile file, boolean isOverwrite) {
        List<HollandQuestion> newQuestions = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();
        int successCount = 0;
        int errorCount = 0;

        Set<String> validRiasec = Set.of("R", "I", "A", "S", "E", "C");

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            // Bỏ qua dòng header (dòng 0), bắt đầu đọc từ dòng 1
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    // Cột 1: Nội dung câu hỏi (Bắt buộc)
                    Cell contentCell = row.getCell(1);
                    String content = getCellValueAsString(contentCell);
                    if (content == null || content.trim().isEmpty()) {
                        throw new RuntimeException("Nội dung câu hỏi bị trống.");
                    }

                    // Cột 2: Nhóm RIASEC (Bắt buộc)
                    Cell riasecCell = row.getCell(2);
                    String riasec = getCellValueAsString(riasecCell);
                    if (riasec == null || !validRiasec.contains(riasec.toUpperCase().trim())) {
                        throw new RuntimeException("Nhóm RIASEC không hợp lệ (Phải là R, I, A, S, E hoặc C).");
                    }

                    // Cột 3: Trạng thái (Mặc định là Tắt nếu để trống hoặc sai format)
                    Cell statusCell = row.getCell(3);
                    String statusStr = getCellValueAsString(statusCell);
                    boolean isActive = statusStr != null && statusStr.trim().equalsIgnoreCase("Bật");

                    // Tạo entity
                    HollandQuestion question = new HollandQuestion();
                    question.setContent(content.trim());
                    question.setRiasecCategory(riasec.toUpperCase().trim());
                    question.setIsActive(isActive);
                    question.setCreatedAt(Instant.now());

                    newQuestions.add(question);
                    successCount++;
                } catch (Exception e) {
                    errorCount++;
                    errorMessages.add("Dòng " + (i + 1) + ": " + e.getMessage());
                }
            }

            // Xử lý lưu database
            if (!newQuestions.isEmpty()) {
                if (isOverwrite) {
                    // Nếu ghi đè -> Xóa toàn bộ dữ liệu cũ trước khi lưu
                    hollandQuestionRepository.deleteAll();
                    // Ghi log xóa dữ liệu cũ
                    auditlogService.logAction(currentUserId, "DELETE_ALL_HOLLAND_QUESTIONS", "HollandQuestion", null, null, null);
                }
                hollandQuestionRepository.saveAll(newQuestions);
                auditlogService.logAction(currentUserId, "IMPORT_HOLLAND_QUESTIONS", "HollandQuestion", null, "isOverwrite=" + isOverwrite, newQuestions.size() + " records");
            }

        } catch (IOException e) {
            log.error("Lỗi đọc file excel", e);
            throw new RuntimeException("File Excel không hợp lệ hoặc bị hỏng.");
        }

        return ImportHollandResponse.builder()
                .successCount(successCount)
                .errorCount(errorCount)
                .errorMessages(errorMessages)
                .build();
    }

    // Hàm helper để đọc an toàn các định dạng cell khác nhau
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }
}
