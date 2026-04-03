package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.goalinproject.customer_relationship_management.dto.request.ImportConfirmRequest;
import org.example.goalinproject.customer_relationship_management.dto.request.LeadExcelRowDto;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
// Bạn sẽ cần tạo CrmSaleProfileRepository nếu chưa có
import org.example.goalinproject.customer_relationship_management.dto.request.LeadSearchRequest;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadPoolService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CrmLeadPoolServiceImpl implements CrmLeadPoolService {

    private final CrmLeadRepository crmLeadRepository;
    private final CrmSaleProfileRepository crmSaleProfileRepository;
    private final CrmStageRepository crmStageRepository;
    private final CrmPipelineRepository crmPipelineRepository;
    private final CrmAuditLogRepository crmAuditLogRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListResponse> getUnassignedLeads(LeadSearchRequest request, Pageable pageable) {
        // Tận dụng lại hàm search động đã viết ở Nhóm 1
        return crmLeadRepository.searchLeadsDynamic(request, pageable);
    }

    @Override
    @Transactional
    public void claimBulkLeads(List<Long> leadIds, Long saleId) {
        CrmSaleProfile profile = getAndValidateCapacity(saleId, leadIds.size());

        List<CrmLead> leads = crmLeadRepository.findAllById(leadIds);
        for (CrmLead lead : leads) {
            if (lead.getAssignedTo() != null) {
                throw new RuntimeException("Lead ID " + lead.getId() + " đã có người nhận.");
            }
            lead.setAssignedTo(saleId);
            lead.setSlaDeadline(LocalDateTime.now().plusHours(4)); // SLA 4 tiếng
        }

        // Cập nhật lại số Lead đang cầm
        profile.setCurrentLeadsCount(profile.getCurrentLeadsCount() + leads.size());

        crmLeadRepository.saveAll(leads);
        crmSaleProfileRepository.save(profile);
    }

    @Override
    @Transactional
    public void claimLead(Long leadId, Long saleId) {
        claimBulkLeads(List.of(leadId), saleId);
    }

    @Override
    @Transactional
    public void releaseLead(Long leadId, Long saleId) {
        CrmLead lead = crmLeadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead không tồn tại"));

        if (!saleId.equals(lead.getAssignedTo())) {
            throw new RuntimeException("Bạn không thể trả Lead của người khác");
        }

        // Trả về ao chung
        lead.setAssignedTo(null);
        lead.setSlaDeadline(null);
        crmLeadRepository.save(lead);

        // Giảm số lượng Lead Sale đang cầm
        CrmSaleProfile profile = crmSaleProfileRepository.findByUserId(saleId).orElse(null);
        if (profile != null && profile.getCurrentLeadsCount() > 0) {
            profile.setCurrentLeadsCount(profile.getCurrentLeadsCount() - 1);
            crmSaleProfileRepository.save(profile);
        }
    }

    @Override
    @Transactional
    public void assignBulkLeads(List<Long> leadIds, Long assigneeId) {
        // Lấy Manager quyền lực ép số (có thể vượt quá max_leads_capacity nếu muốn)
        List<CrmLead> leads = crmLeadRepository.findAllById(leadIds);
        for (CrmLead lead : leads) {
            lead.setAssignedTo(assigneeId);
            lead.setSlaDeadline(LocalDateTime.now().plusHours(4));
        }

        CrmSaleProfile profile = crmSaleProfileRepository.findByUserId(assigneeId).orElse(null);
        if (profile != null) {
            profile.setCurrentLeadsCount(profile.getCurrentLeadsCount() + leads.size());
            crmSaleProfileRepository.save(profile);
        }

        crmLeadRepository.saveAll(leads);
    }

    @Override
    @Transactional
    public int distributeLeadsAuto(Long pipelineId) {
        // 1. Lấy danh sách Lead chưa có chủ NHƯNG CHỈ TRONG PIPELINE ĐANG XÉT
        List<CrmLead> unassignedLeads = crmLeadRepository.findByAssignedToIsNullAndPipelineId(pipelineId);

        if (unassignedLeads.isEmpty()) {
            return 0; // Ao của luồng này đang trống
        }

        int distributedCount = 0;

        for (CrmLead lead : unassignedLeads) {
            // 2. Gọi "Bộ não" Round-Robin tìm Sale phù hợp nhất CHO LUỒNG NÀY
            Long bestSaleId = crmLeadRepository.findNextSaleIdRoundRobinForPipeline(pipelineId);

            // 🌟 Nếu trả về null nghĩa là: Không có Sale nào bật nhận số
            // HOẶC tất cả Sale đều đã full sức chứa của luồng này.
            if (bestSaleId == null) {
                break; // Dừng chia, để ngâm khách trong Ao chờ Sale xử lý bớt khách cũ
            }

            // 3. Giao Lead cho Sale vừa tìm được
            lead.setAssignedTo(bestSaleId);
            lead.setSlaDeadline(LocalDateTime.now().plusHours(4)); // Hạn chót 4 tiếng phải gọi

            // 🚨 CỰC KỲ QUAN TRỌNG: Phải saveAndFlush ngay lập tức!
            // Nếu không Flush, Database chưa kịp cập nhật, vòng lặp tiếp theo câu Native Query
            // sẽ lại đếm ra số cũ và tiếp tục dí khách cho cùng 1 Sale đó.
            crmLeadRepository.saveAndFlush(lead);

            distributedCount++;
        }

        return distributedCount;
    }

    @Override
    @Transactional
    public int revokeOverdueLeads() {
        // Tìm các Lead có SLA Deadline < Thời gian hiện tại VÀ đang có người nhận
        List<CrmLead> overdueLeads = crmLeadRepository.findOverdueLeads(LocalDateTime.now());

        int count = 0;
        for (CrmLead lead : overdueLeads) {
            Long failedSaleId = lead.getAssignedTo();

            // Ném lại vào Ao
            lead.setAssignedTo(null);
            lead.setSlaDeadline(null);

            // Trừ số lượng của Sale
            CrmSaleProfile profile = crmSaleProfileRepository.findByUserId(failedSaleId).orElse(null);
            if (profile != null && profile.getCurrentLeadsCount() > 0) {
                profile.setCurrentLeadsCount(profile.getCurrentLeadsCount() - 1);
                crmSaleProfileRepository.save(profile);
            }
            count++;
        }

        crmLeadRepository.saveAll(overdueLeads);
        return count;
    }

    // --- Hàm tiện ích ---
    private CrmSaleProfile getAndValidateCapacity(Long saleId, int requestedAmount) {
        CrmSaleProfile profile = crmSaleProfileRepository.findByUserId(saleId)
                .orElseThrow(() -> new RuntimeException("Hồ sơ Sale không tồn tại"));

        if (!profile.getIsAutoReceive()) {
            throw new RuntimeException("Bạn đang tắt trạng thái nhận khách.");
        }

        if (profile.getCurrentLeadsCount() + requestedAmount > profile.getMaxLeadsCapacity()) {
            throw new RuntimeException("Đã vượt quá giới hạn chăm sóc (" + profile.getMaxLeadsCapacity() + "). Vui lòng xử lý khách cũ trước.");
        }
        return profile;
    }

    @Override
    @Transactional
    public ImportResultResponse importLeadsFromExcel(MultipartFile file, Long pipelineId, String utmSource, String duplicateHandle) {
        Long firstStageId = crmStageRepository.findFirstByPipelineIdOrderByOrderIndexAsc(pipelineId)
                .map(CrmStage::getId)
                .orElseThrow(() -> new RuntimeException("Pipeline này chưa cấu hình các bước."));

        Set<String> existingPhones = crmLeadRepository.findAllExistingPhones();
        List<CrmLead> leadsToSave = new ArrayList<>(); // Hứng cả Insert và Update
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int totalRows = 0;

        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();
            if (rows.hasNext()) rows.next();

            int rowIndex = 1;
            while (rows.hasNext()) {
                rowIndex++;
                Row currentRow = rows.next();
                totalRows++;

                try {
                    String rawName = getCellValue(currentRow.getCell(0));
                    String rawPhone = getCellValue(currentRow.getCell(1));
                    String rawEmail = getCellValue(currentRow.getCell(2));
                    String rawSchool = getCellValue(currentRow.getCell(3));
                    String rawDemand = getCellValue(currentRow.getCell(4));
                    String rawNote = getCellValue(currentRow.getCell(5));

                    if (rawName.isEmpty() || rawPhone.isEmpty()) {
                        errors.add("Dòng " + rowIndex + ": Thiếu Tên hoặc SĐT.");
                        continue;
                    }

                    String cleanedPhone = rawPhone.replaceAll("[^0-9]", "");

                    // 🌟 XỬ LÝ TRÙNG LẶP DỰA TRÊN LỰA CHỌN CỦA ADMIN
                    if (existingPhones.contains(cleanedPhone)) {
                        if ("skip".equals(duplicateHandle)) {
                            errors.add("Dòng " + rowIndex + ": SĐT " + rawPhone + " đã tồn tại (Bỏ qua).");
                            continue;
                        } else if ("overwrite".equals(duplicateHandle)) {
                            // Tìm Lead cũ ra để ghi đè (Cập nhật)
                            CrmLead existingLead = crmLeadRepository.findFirstByPhoneNative(cleanedPhone).orElse(null);

                            if (existingLead != null) {
                                // Lấy Data cũ ra, nếu chưa có thì tạo mới
                                Map<String, Object> customData = existingLead.getCustomData() != null
                                        ? new HashMap<>(existingLead.getCustomData())
                                        : new HashMap<>();

                                // Ghi đè thông tin mới
                                if (!rawName.isEmpty()) customData.put("raw_name", rawName);
                                if (!rawEmail.isEmpty()) customData.put("raw_email", rawEmail);
                                if (!rawSchool.isEmpty()) customData.put("raw_school", rawSchool);
                                if (!rawDemand.isEmpty()) customData.put("raw_demand", rawDemand);
                                if (!rawNote.isEmpty()) customData.put("raw_note", rawNote);
                                customData.put("last_imported_at", LocalDateTime.now().toString());

                                existingLead.setCustomData(customData);
                                existingLead.setUtmSource(utmSource); // Cập nhật lại nguồn mới nhất

                                leadsToSave.add(existingLead); // Lưu đè lên
                                successCount++;
                            } else {
                                errors.add("Dòng " + rowIndex + ": Lỗi không tìm thấy khách để ghi đè.");
                            }
                            continue; // Xong dòng này, nhảy dòng tiếp theo
                        }
                    }

                    // 🌟 XỬ LÝ INSERT MỚI (Trường hợp không trùng)
                    Map<String, Object> customData = new HashMap<>();
                    customData.put("raw_name", rawName);
                    customData.put("raw_phone", cleanedPhone);
                    if (!rawEmail.isEmpty()) customData.put("raw_email", rawEmail);
                    if (!rawSchool.isEmpty()) customData.put("raw_school", rawSchool);
                    if (!rawDemand.isEmpty()) customData.put("raw_demand", rawDemand);
                    if (!rawNote.isEmpty()) customData.put("raw_note", rawNote);
                    customData.put("import_source", "Excel Import");
                    customData.put("import_at", LocalDateTime.now().toString());

                    CrmLead lead = CrmLead.builder()
                            .pipelineId(pipelineId)
                            .stageId(firstStageId)
                            .utmSource(utmSource)
                            .customData(customData)
                            .assignedTo(null)
                            .version(1)
                            .lastInteractionAt(LocalDateTime.now())
                            .build();

                    leadsToSave.add(lead);
                    existingPhones.add(cleanedPhone);
                    successCount++;

                } catch (Exception e) {
                    errors.add("Dòng " + rowIndex + ": Lỗi định dạng dữ liệu.");
                }
            }

            // Lưu toàn bộ (Bao gồm cả Cập nhật khách cũ và Tạo khách mới)
            if (!leadsToSave.isEmpty()) {
                crmLeadRepository.saveAll(leadsToSave);
            }

        } catch (Exception e) {
            throw new RuntimeException("Lỗi đọc file Excel: " + e.getMessage());
        }

        return ImportResultResponse.builder()
                .totalRows(totalRows)
                .successCount(successCount)
                .errorCount(errors.size())
                .errorDetails(errors)
                .build();
    }

    /**
     * Hàm bổ trợ đọc Cell Excel an toàn
     * Xử lý lỗi nhảy định dạng số khoa học (E+) của Excel cho Số điện thoại
     */
    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                // Chuyển đổi số về dạng chuỗi nguyên (Ví dụ: 0987.0 -> "0987")
                return new java.text.DecimalFormat("0").format(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PipelinePoolSummaryResponse> getPoolSummaries() {
        List<CrmPipeline> pipelines = crmPipelineRepository.findAll();
        return pipelines.stream().map(p -> {
            long unassigned = crmLeadRepository.countByPipelineIdAndAssignedToIsNull(p.getId());
            long total = crmLeadRepository.countByPipelineId(p.getId());
            return PipelinePoolSummaryResponse.builder()
                    .pipelineId(p.getId())
                    .pipelineName(p.getName())
                    .unassignedCount(unassigned)
                    .totalLeads(total)
                    .build();
        }).toList();
    }

    // ==========================================
    // 🌟 BƯỚC 1: PHÂN TÍCH FILE EXCEL
    // ==========================================
    @Override
    public ImportAnalyzeResponse analyzeExcelFile(MultipartFile file) {
        Set<String> existingPhones = crmLeadRepository.findAllExistingPhones();

        List<LeadExcelRowDto> validRows = new ArrayList<>();
        List<DuplicateConflictDto> conflictRows = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int totalRows = 0;

        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();
            if (rows.hasNext()) rows.next(); // Skip header

            int rowIndex = 1;
            while (rows.hasNext()) {
                rowIndex++;
                Row currentRow = rows.next();
                totalRows++;

                try {
                    String rawName = getCellValue(currentRow.getCell(0));
                    String rawPhone = getCellValue(currentRow.getCell(1));
                    String rawEmail = getCellValue(currentRow.getCell(2));
                    String rawSchool = getCellValue(currentRow.getCell(3));
                    String rawDemand = getCellValue(currentRow.getCell(4));
                    String rawNote = getCellValue(currentRow.getCell(5));

                    if (rawName.isEmpty() || rawPhone.isEmpty()) {
                        errors.add("Dòng " + rowIndex + ": Thiếu Tên hoặc SĐT.");
                        continue;
                    }

                    String cleanedPhone = rawPhone.replaceAll("[^0-9]", "");
                    LeadExcelRowDto rowData = LeadExcelRowDto.builder()
                            .rawName(rawName).rawPhone(cleanedPhone).rawEmail(rawEmail)
                            .rawSchool(rawSchool).rawDemand(rawDemand).rawNote(rawNote)
                            .build();

                    // KIỂM TRA TRÙNG
                    if (existingPhones.contains(cleanedPhone)) {
                        // Lấy thông tin khách cũ ra để cho Admin soi
                        CrmLead existingLead = crmLeadRepository.findFirstByPhoneNative(cleanedPhone).orElse(null);
                        if (existingLead != null) {
                            String oldName = existingLead.getCustomData() != null ? (String) existingLead.getCustomData().get("raw_name") : "Khách hệ thống";

                            conflictRows.add(DuplicateConflictDto.builder()
                                    .rowIndex(rowIndex)
                                    .phone(cleanedPhone)
                                    .existingLeadId(existingLead.getId())
                                    .existingName(oldName)
                                    .existingSaleId(existingLead.getAssignedTo())
                                    .excelData(rowData)
                                    .build());
                        } else {
                            errors.add("Dòng " + rowIndex + ": SĐT " + rawPhone + " bị trùng lặp nội bộ file.");
                        }
                    } else {
                        // KHÁCH MỚI TINH
                        validRows.add(rowData);
                        existingPhones.add(cleanedPhone); // Ngăn trùng ngay trong 1 file
                    }

                } catch (Exception e) {
                    errors.add("Dòng " + rowIndex + ": Lỗi định dạng.");
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Lỗi đọc file Excel.");
        }

        return ImportAnalyzeResponse.builder()
                .totalRows(totalRows)
                .validRows(validRows)
                .conflictRows(conflictRows)
                .errorDetails(errors)
                .build();
    }


    // ==========================================
    // 🌟 BƯỚC 2: CHỐT LƯU VÀO DATABASE
    // ==========================================
    @Override
    @Transactional
    public void confirmImport(ImportConfirmRequest request) {
        Long firstStageId = crmStageRepository.findFirstByPipelineIdOrderByOrderIndexAsc(request.getPipelineId())
                .map(CrmStage::getId)
                .orElseThrow(() -> new RuntimeException("Pipeline này chưa cấu hình các bước."));

        List<CrmLead> leadsToSave = new ArrayList<>();

        // 1. TẠO KHÁCH MỚI (Từ list hợp lệ)
        if (request.getLeadsToCreate() != null) {
            for (LeadExcelRowDto dto : request.getLeadsToCreate()) {
                Map<String, Object> customData = new HashMap<>();
                customData.put("raw_name", dto.getRawName());
                customData.put("raw_phone", dto.getRawPhone());
                if (dto.getRawEmail() != null && !dto.getRawEmail().isEmpty()) customData.put("raw_email", dto.getRawEmail());
                if (dto.getRawSchool() != null && !dto.getRawSchool().isEmpty()) customData.put("raw_school", dto.getRawSchool());
                if (dto.getRawDemand() != null && !dto.getRawDemand().isEmpty()) customData.put("raw_demand", dto.getRawDemand());
                if (dto.getRawNote() != null && !dto.getRawNote().isEmpty()) customData.put("raw_note", dto.getRawNote());

                customData.put("import_source", "Excel Import");
                customData.put("import_at", LocalDateTime.now().toString());

                CrmLead newLead = CrmLead.builder()
                        .pipelineId(request.getPipelineId())
                        .stageId(firstStageId)
                        .utmSource(request.getUtmSource())
                        .customData(customData)
                        .assignedTo(null) // Đổ vào Ao chung
                        .version(1)
                        .lastInteractionAt(LocalDateTime.now())
                        .build();
                leadsToSave.add(newLead);
            }
        }

        // 2. GHI ĐÈ KHÁCH CŨ (Dựa vào ID Admin gửi lên)
        if (request.getLeadsToOverwrite() != null) {
            for (ImportConfirmRequest.OverwriteLeadDto overwriteDto : request.getLeadsToOverwrite()) {
                CrmLead existingLead = crmLeadRepository.findById(overwriteDto.getExistingLeadId()).orElse(null);
                if (existingLead != null) {
                    Map<String, Object> customData = existingLead.getCustomData() != null
                            ? new HashMap<>(existingLead.getCustomData()) : new HashMap<>();

                    LeadExcelRowDto dto = overwriteDto.getNewData();
                    if (dto.getRawName() != null && !dto.getRawName().isEmpty()) customData.put("raw_name", dto.getRawName());
                    if (dto.getRawEmail() != null && !dto.getRawEmail().isEmpty()) customData.put("raw_email", dto.getRawEmail());
                    if (dto.getRawSchool() != null && !dto.getRawSchool().isEmpty()) customData.put("raw_school", dto.getRawSchool());
                    if (dto.getRawDemand() != null && !dto.getRawDemand().isEmpty()) customData.put("raw_demand", dto.getRawDemand());
                    if (dto.getRawNote() != null && !dto.getRawNote().isEmpty()) customData.put("raw_note", dto.getRawNote());

                    customData.put("last_imported_at", LocalDateTime.now().toString());
                    existingLead.setCustomData(customData);
                    existingLead.setUtmSource(request.getUtmSource()); // Cập nhật nguồn mới

                    leadsToSave.add(existingLead);
                }
            }
        }

        if (!leadsToSave.isEmpty()) {
            crmLeadRepository.saveAll(leadsToSave);
        }
    }

    @Override
    @Transactional
    public void moveLeadsToAnotherPipeline(List<Long> leadIds, Long newPipelineId, Long managerId) {
        if (leadIds == null || leadIds.isEmpty()) return;

        // 1. Tìm cột đầu tiên của Luồng mới (để ném khách vào đó)
        CrmStage firstStage = crmStageRepository.findByPipelineIdOrderByOrderIndexAsc(newPipelineId)
                .stream().findFirst()
                .orElseThrow(() -> new RuntimeException("Luồng mới chưa có cột (Stage) nào được thiết lập!"));

        List<CrmLead> leads = crmLeadRepository.findAllById(leadIds);

        for (CrmLead lead : leads) {
            Long oldAssigneeId = lead.getAssignedTo();

            // Nếu khách đang có Sale chăm, phải trừ KPI sức chứa (Capacity) của Sale đó
            if (oldAssigneeId != null) {
                // 🌟 Lấy dữ liệu tươi từ DB để trừ cho chuẩn xác, không dùng 캐ache
                crmSaleProfileRepository.findByUserId(oldAssigneeId).ifPresent(profile -> {
                    int currentCount = profile.getCurrentLeadsCount() != null ? profile.getCurrentLeadsCount() : 0;
                    if (currentCount > 0) {
                        profile.setCurrentLeadsCount(currentCount - 1);
                        crmSaleProfileRepository.save(profile);
                    }
                });
            }

            // Chuyển hộ khẩu sang luồng mới
            lead.setPipelineId(newPipelineId);
            lead.setStageId(firstStage.getId());

            // 🌟 Đưa về Ao chung của luồng mới (Tước quyền chăm sóc)
            lead.setAssignedTo(null);

            // 🌟 Xóa luôn lý do rớt (nếu khách này trước đó từng bị đánh rớt ở luồng cũ)
            lead.setLostReasonId(null);

            lead.setUpdatedAt(LocalDateTime.now());
            if (managerId != null) {
                lead.setUpdatedBy(managerId);
            }
        }

        // 🌟 Dùng saveAllAndFlush để ép Hibernate ghi thẳng câu lệnh UPDATE xuống Database ngay lập tức (Xóa null thành công 100%)
        crmLeadRepository.saveAllAndFlush(leads);

        // Ghi Log
        crmAuditLogRepository.save(CrmAuditLog.builder()
                .actionType("MOVE_PIPELINE")
                .description("Chuyển " + leads.size() + " khách hàng sang luồng mới (ID: " + newPipelineId + ") và tước quyền Sale cũ.")
                .createdBy(managerId)
                .build());
    }
}
