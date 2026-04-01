package org.example.goalinproject.e_contract.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.media.service.FileStorageService;
import org.example.goalinproject.e_contract.dto.request.BulkAssignContractRequest;
import org.example.goalinproject.e_contract.dto.request.CreateTemplateRequest;
import org.example.goalinproject.e_contract.dto.request.SignDocumentRequest;
import org.example.goalinproject.e_contract.dto.response.BulkAssignResponse;
import org.example.goalinproject.e_contract.service.EContractService;
import org.example.goalinproject.e_contract.service.PdfEngineService;
import org.example.goalinproject.entity.DocumentTemplate;
import org.example.goalinproject.entity.SignedDocument;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.DocumentTemplateRepository;
import org.example.goalinproject.repository.SignedDocumentRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class EContractServiceImpl implements EContractService {

    private final DocumentTemplateRepository templateRepository;
    private final SignedDocumentRepository signedDocRepository;
    private final UserRepository userRepository;
    private final PdfEngineService pdfEngineService;
    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;

    @Override
    public List<Map<String, Object>> getAllContracts() {
        List<SignedDocument> documents = signedDocRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        List<Map<String, Object>> result = new ArrayList<>();

        for (SignedDocument doc : documents) {
            try {
                Map<String, Object> map = new HashMap<>();
                map.put("id", doc.getId());
                map.put("templateCode", doc.getTemplate() != null ? doc.getTemplate().getCode() : "Mẫu đã bị xóa");
                map.put("userId", doc.getUserId());
                map.put("status", doc.getStatus());
                map.put("signedAt", doc.getSignedAt());
                map.put("pdfUrl", doc.getSignedPdfUrl());
                result.add(map);
            } catch (Exception e) {
                log.warn("Lỗi parse data tại ID: {}", doc.getId());
            }
        }
        return result;
    }

    @Override
    @Transactional
    public void createTemplate(User admin, MultipartFile file, String dataJson) {
        try {
            CreateTemplateRequest request = objectMapper.readValue(dataJson, CreateTemplateRequest.class);
            if (templateRepository.findByCode(request.getCode()).isPresent()) {
                throw new RuntimeException("Mã Hợp đồng " + request.getCode() + " đã tồn tại.");
            }
            String pdfUrl = fileStorageService.uploadFile(file, "contract_templates");

            DocumentTemplate template = DocumentTemplate.builder()
                    .code(request.getCode())
                    .name(request.getName())
                    .blankPdfUrl(pdfUrl)
                    .mappingConfig(request.getMappingConfig())
                    .createdBy(admin.getId())
                    .build();
            templateRepository.save(template);
        } catch (Exception e) {
            throw new RuntimeException("Tạo mẫu thất bại: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public BulkAssignResponse bulkAssignContracts(BulkAssignContractRequest request, Long adminId) {
        // Kiểm tra đầu vào xem có chọn mẫu nào không
        if (request.getTemplateCodes() == null || request.getTemplateCodes().isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ít nhất 1 mẫu hợp đồng!");
        }

        int successCount = 0;
        int skippedCount = 0;
        List<String> failedEmails = new ArrayList<>();

        // 1. Lấy tất cả các mẫu hợp đồng Admin đã chọn lên từ Database
        List<DocumentTemplate> selectedTemplates = new ArrayList<>();
        for (String code : request.getTemplateCodes()) {
            templateRepository.findByCode(code).ifPresent(selectedTemplates::add);
        }

        // 2. Vòng lặp 1: Duyệt qua từng Email người nhận
        for (String email : request.getEmails()) {
            try {
                User user = userRepository.findByEmail(email).orElse(null);
                if (user == null) {
                    skippedCount += selectedTemplates.size(); // Cộng dồn số lượng bỏ qua
                    failedEmails.add(email + " (Không tìm thấy tài khoản)");
                    continue; // Chuyển sang email tiếp theo
                }

                // 3. Vòng lặp 2: Giao từng mẫu hợp đồng cho User này
                for (DocumentTemplate template : selectedTemplates) {
                    // Kiểm tra xem User này ĐÃ BỊ GIAO mẫu này và đang chờ ký chưa?
                    boolean isAlreadyPending = signedDocRepository.existsByUserIdAndTemplate_CodeAndStatus(
                            user.getId(), template.getCode(), "PENDING");

                    if (isAlreadyPending) {
                        skippedCount++;
                        failedEmails.add(email + " - Mã: " + template.getCode() + " (Đang chờ ký rồi)");
                        continue; // Bỏ qua mẫu này, xét tiếp mẫu khác
                    }

                    // Nếu chưa có, tiến hành giao mẫu (Tạo mới lệnh PENDING)
                    SignedDocument pendingDoc = SignedDocument.builder()
                            .template(template)
                            .userId(user.getId())
                            .status("PENDING")
                            .assignedBy(adminId)
                            .build();

                    signedDocRepository.save(pendingDoc);
                    successCount++;
                }

            } catch (Exception e) {
                skippedCount += selectedTemplates.size();
                failedEmails.add(email + " (Lỗi hệ thống)");
            }
        }
        return new BulkAssignResponse(successCount, skippedCount, failedEmails);
    }

    @Override
    public List<Map<String, Object>> getPendingContracts(Long userId) {
        // TÌM TẤT CẢ CÁC HỢP ĐỒNG ĐANG PENDING CỦA USER NÀY (Thay vì chỉ tìm 1 cái đầu tiên)
        List<SignedDocument> pendingDocs = signedDocRepository.findAllByUserIdAndStatus(userId, "PENDING");

        // Nếu không có hợp đồng nào, trả về danh sách rỗng thay vì ném lỗi văng màn hình
        if (pendingDocs.isEmpty()) {
            return new ArrayList<>();
        }

        List<Map<String, Object>> resultList = new ArrayList<>();

        // Map từng cái hợp đồng vào danh sách trả về
        for (SignedDocument doc : pendingDocs) {
            DocumentTemplate template = doc.getTemplate();
            Map<String, Object> safeResult = new HashMap<>();
            safeResult.put("id", template.getId());
            safeResult.put("code", template.getCode());
            safeResult.put("name", template.getName());
            safeResult.put("mappingConfig", template.getMappingConfig());

            resultList.add(safeResult);
        }

        return resultList;
    }

    @Override
    public byte[] streamTemplatePdf(String code) {
        try {
            DocumentTemplate template = templateRepository.findByCode(code)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy mẫu Hợp đồng!"));

            HttpURLConnection connection = (HttpURLConnection) new URL(template.getBlankPdfUrl()).openConnection();
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0");
            connection.setRequestMethod("GET");

            if (connection.getResponseCode() != 200) {
                throw new RuntimeException("Cloudinary từ chối truy cập.");
            }
            try (InputStream in = connection.getInputStream()) {
                return in.readAllBytes();
            }
        } catch (Exception e) {
            throw new RuntimeException("Lỗi tải PDF: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public String signContract(User user, SignDocumentRequest request, String ipAddress, String userAgent) {
        try {
            SignedDocument pendingDoc = signedDocRepository.findFirstByUserIdAndStatus(user.getId(), "PENDING")
                    .orElseThrow(() -> new RuntimeException("Bạn không có hợp đồng nào đang chờ ký."));
            DocumentTemplate template = pendingDoc.getTemplate();

            byte[] blankPdfBytes = streamTemplatePdf(template.getCode()); // Tái sử dụng hàm tải PDF

            Map<String, String> userData = request.getFormData() != null ? request.getFormData() : new HashMap<>();
            userData.put("signDate", LocalDateTime.now().toLocalDate().toString());

            byte[] signedPdfBytes = pdfEngineService.signDocument(blankPdfBytes, request.getBase64Signature(), template.getMappingConfig(), userData);

            String fileHash = calculateSHA256(signedPdfBytes);
            String fileName = "signed_contract_" + user.getId() + "_" + UUID.randomUUID().toString().substring(0, 8);
            String signedPdfUrl = fileStorageService.uploadFile(signedPdfBytes, "signed_contracts", fileName);

            pendingDoc.setStatus("SIGNED");
            pendingDoc.setSignedPdfUrl(signedPdfUrl);
            pendingDoc.setFileHash(fileHash);
            pendingDoc.setSignerIp(ipAddress);
            pendingDoc.setSignerUserAgent(userAgent);
            pendingDoc.setSignedAt(LocalDateTime.now());
            signedDocRepository.save(pendingDoc);

            return signedPdfUrl;
        } catch (Exception e) {
            log.error("Lỗi ký: ", e);
            throw new RuntimeException("Xử lý ký thất bại: " + e.getMessage());
        }
    }

    private String calculateSHA256(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] encodedhash = digest.digest(data);
        StringBuilder hexString = new StringBuilder(2 * encodedhash.length);
        for (byte b : encodedhash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }
}