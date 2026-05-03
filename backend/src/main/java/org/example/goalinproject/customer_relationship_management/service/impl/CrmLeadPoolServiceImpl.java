package org.example.goalinproject.customer_relationship_management.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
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
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmLeadPoolServiceImpl implements CrmLeadPoolService {

    private final CrmLeadRepository crmLeadRepository;
    private final CrmSaleProfileRepository crmSaleProfileRepository;
    private final CrmStageRepository crmStageRepository;
    private final CrmPipelineRepository crmPipelineRepository;
    private final CrmAuditLogRepository crmAuditLogRepository;
    private final CrmActivityRepository crmActivityRepository;
    private final CrmSalePipelineConfigRepository crmSalePipelineConfigRepository;

    private final StringRedisTemplate redisTemplate;
    private static final String DISTRIBUTE_LOCK_KEY = "CRM_AUTO_DISTRIBUTE_LOCK";
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListResponse> getUnassignedLeads(LeadSearchRequest request, Pageable pageable) {
        Page<LeadListResponse> page = crmLeadRepository.searchLeadsDynamic(request, pageable);

        // 🌟 BATCH FETCHING: Gom ID nhân viên và map Email (Tương tự bên Admin)
        Set<Long> assigneeIds = page.getContent().stream()
                .map(LeadListResponse::getAssignedTo)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (!assigneeIds.isEmpty()) {
            Map<Long, String> emailMap = userRepository.findAllById(assigneeIds).stream()
                    .collect(Collectors.toMap(User::getId, User::getEmail));

            page.getContent().forEach(dto -> {
                if (dto.getAssignedTo() != null) {
                    dto.setAssigneeEmail(emailMap.getOrDefault(dto.getAssignedTo(), "N/A"));
                }
            });
        }

        return page;
    }

    @Override
    @Transactional
    public void claimBulkLeads(List<Long> leadIds, Long saleId) {
        // 1. Kiểm tra Sale có tồn tại không
        CrmSaleProfile profile = crmSaleProfileRepository.findByUserId(saleId)
                .orElseThrow(() -> new RuntimeException("Hồ sơ Sale không tồn tại"));

        if (!profile.getIsAutoReceive()) {
            throw new RuntimeException("Bạn đang tắt trạng thái nhận khách.");
        }

        // 2. Chạy lệnh Update Atomic (Cộng trước, bắt ngoại lệ sau)
        // Nếu câu SQL trả về 0 nghĩa là đã chạm trần Max Capacity, không cho cộng nữa
        int updated = crmSaleProfileRepository.updateCapacityAtomic(profile.getUserId(), leadIds.size());
        if (updated == 0) {
            throw new RuntimeException("Đã vượt quá giới hạn sức chứa. Vui lòng xử lý khách cũ trước khi nhận thêm.");
        }

        try {
            // 3. Giao Lead
            LocalDateTime slaDeadline = LocalDateTime.now().plusHours(4);
            int claimedCount = crmLeadRepository.claimLeadsAtomic(leadIds, saleId, slaDeadline);

            if (claimedCount < leadIds.size()) {
                throw new RuntimeException("Một số khách hàng đã bị Sale khác nhận trước. Vui lòng tải lại trang Ao chung!");
            }

            // 4. Ghi log hệ thống
            for (Long leadId : leadIds) {
                crmActivityRepository.save(CrmActivity.builder()
                        .leadId(leadId)
                        .activityType("SYSTEM_LOG")
                        .content("Sale #" + saleId + " đã chủ động nhận khách từ Ao chung.")
                        .createdBy(saleId)
                        .build());
            }
        } catch (Exception e) {
            // 🚨 NẾU CÓ LỖI (Vd: tranh giành khách thất bại), PHẢI TRẢ LẠI SỨC CHỨA NGAY LẬP TỨC
            crmSaleProfileRepository.updateCapacityAtomic(profile.getUserId(), -leadIds.size());
            throw e;
        }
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
        // 🌟 Gọi hàm trừ số nguyên tử (-1) thay vì Get/Set
        CrmSaleProfile profile = crmSaleProfileRepository.findByUserId(saleId).orElse(null);
        if (profile != null) {
            crmSaleProfileRepository.updateCapacityAtomic(profile.getUserId(), -1);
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
        // 🌟 BẢO VỆ 1: DISTRIBUTED LOCK BẰNG REDIS
        // Tên khóa riêng biệt cho từng Pipeline để không chặn các luồng khác nhau
        String lockKey = DISTRIBUTE_LOCK_KEY + "_" + pipelineId;
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, "LOCKED", java.time.Duration.ofSeconds(15));

        if (Boolean.FALSE.equals(acquired)) {
            return 0;
        }

        try {
            // 1. Lấy danh sách khách vô chủ
            List<CrmLead> unassignedLeads = crmLeadRepository.findByAssignedToIsNullAndPipelineId(pipelineId);
            if (unassignedLeads.isEmpty()) return 0;

            // 2. Lấy TẤT CẢ cấu hình luồng của Pipeline này lên
            List<CrmSalePipelineConfig> configs = crmSalePipelineConfigRepository.findByPipelineId(pipelineId);

            // Tạo class tạm chứa thông tin của Sale để tính toán trên RAM
            class SaleState {
                Long userId;
                int currentTotal, maxTotal;         // Sức chứa tổng
                int currentInPipeline, maxInPipeline; // Sức chứa tại luồng
                CrmSaleProfile profile;
            }

            List<SaleState> eligibleSales = new ArrayList<>();

            // 3. LỌC CÁC SALE ĐỦ ĐIỀU KIỆN (Kiểm tra cả 2 lớp bảo vệ)
            for (CrmSalePipelineConfig config : configs) {
                if (config.getIsActive() != null && !config.getIsActive()) continue;

                CrmSaleProfile profile = crmSaleProfileRepository.findByUserId(config.getUserId()).orElse(null);

                // 🚨 Đảm bảo Sếp đã bật công tắc "Tự động nhận số"
                if (profile != null && Boolean.TRUE.equals(profile.getIsAutoReceive())) {

                    int currentInPipeline = crmLeadRepository.countActiveLeadsForSaleInPipeline(profile.getUserId(), pipelineId);
                    int currentTotal = profile.getCurrentLeadsCount() != null ? profile.getCurrentLeadsCount() : 0;

                    // 🚨 Đảm bảo chưa chạm trần Sức chứa
                    if (currentInPipeline < config.getMaxCapacity() && currentTotal < profile.getMaxLeadsCapacity()) {
                        SaleState s = new SaleState();
                        s.userId = profile.getUserId();
                        s.currentTotal = currentTotal;
                        s.maxTotal = profile.getMaxLeadsCapacity();
                        s.currentInPipeline = currentInPipeline;
                        s.maxInPipeline = config.getMaxCapacity();
                        s.profile = profile;
                        eligibleSales.add(s);
                    }
                }
            }
            if (eligibleSales.isEmpty()) return 0; // Đội Sale off hết hoặc đã full
            int distributedCount = 0;
            // 4. TIẾN HÀNH CHIA BÀI TRÊN RAM (Thuật toán Round-Robin siêu tốc)
            for (CrmLead lead : unassignedLeads) {
                if (eligibleSales.isEmpty()) break;
                // Sắp xếp: Ai đang đói số ở luồng này nhất thì được ưu tiên chia trước
                eligibleSales.sort(java.util.Comparator.comparingInt(a -> a.currentInPipeline));
                SaleState chosenSale = eligibleSales.get(0);
                // Giao khách
                lead.setAssignedTo(chosenSale.userId);
                lead.setSlaDeadline(LocalDateTime.now().plusHours(4));
                distributedCount++;
                // Update biến đếm ngay trên RAM (Không cần query lại DB)
                chosenSale.currentInPipeline++;
                chosenSale.currentTotal++;
                chosenSale.profile.setCurrentLeadsCount(chosenSale.currentTotal);
                // Nếu Sale này nhận khách xong mà bị đầy -> Đá khỏi danh sách chờ chia
                if (chosenSale.currentInPipeline >= chosenSale.maxInPipeline || chosenSale.currentTotal >= chosenSale.maxTotal) {
                    eligibleSales.remove(0);
                }
            }
            // 5. LƯU TẤT CẢ XUỐNG DATABASE TRONG 1 LẦN DUY NHẤT (Batch Update)
            crmLeadRepository.saveAll(unassignedLeads);
            // LƯU LUÔN SỨC CHỨA CỦA SALE (Do bạn đã cộng trên RAM, giờ phải flush xuống DB)
            List<CrmSaleProfile> profilesToUpdate = configs.stream()
                    .map(c -> crmSaleProfileRepository.findByUserId(c.getUserId()).orElse(null))
                    .filter(java.util.Objects::nonNull)
                    .toList();
            crmSaleProfileRepository.saveAll(profilesToUpdate);

            return distributedCount;

        } finally {
            // 🌟 LUÔN LUÔN NHẢ KHÓA KHI XONG VIỆC, KỂ CẢ KHI CÓ LỖI (EXCEPTION)
            redisTemplate.delete(lockKey);
        }
    }
    @Override
    @Transactional
    public int revokeOverdueLeads() {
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
                crmSaleProfileRepository.updateCapacityAtomic(profile.getUserId(), -1); // Dùng hàm atomic bài trước
            }

            // 🌟 FIX BUG 4: THÊM LOG HỆ THỐNG VÀO TIMELINE CỦA KHÁCH
            crmActivityRepository.save(CrmActivity.builder()
                    .leadId(lead.getId())
                    .activityType("SYSTEM_LOG")
                    .content("🚨 Tự động thu hồi khách hàng về Ao chung do Sale không xử lý trong vòng 4 giờ (Vi phạm SLA).")
                    .createdBy(null) // Của hệ thống
                    .build());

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
        List<CrmLead> leadsToSave = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        // Khai báo biến đếm
        final int[] successCount = {0};
        final int[] totalRows = {0};

        try {
            EasyExcel.read(file.getInputStream(), new AnalysisEventListener<Map<Integer, String>>() {

                @Override
                public void invoke(Map<Integer, String> rowData, AnalysisContext context) {
                    int rowIndex = context.readRowHolder().getRowIndex() + 1;
                    totalRows[0]++;

                    try {
                        String rawName = rowData.getOrDefault(0, "").trim();
                        String rawPhone = rowData.getOrDefault(1, "").trim();
                        String rawEmail = rowData.getOrDefault(2, "").trim();
                        String rawSchool = rowData.getOrDefault(3, "").trim();
                        String rawDemand = rowData.getOrDefault(4, "").trim();
                        String rawNote = rowData.getOrDefault(5, "").trim();

                        if (rawName.isEmpty() || rawPhone.isEmpty()) {
                            errors.add("Dòng " + rowIndex + ": Thiếu Tên hoặc SĐT.");
                            return;
                        }

                        String cleanedPhone = rawPhone.replaceAll("[^0-9]", "");
                        if (cleanedPhone.length() < 9 || cleanedPhone.length() > 11) {
                            errors.add("Dòng " + rowIndex + ": SĐT '" + rawPhone + "' không đúng định dạng (9-11 số).");
                            return; // Bỏ qua dòng này, đi tiếp dòng sau
                        }

                        // 🌟 XỬ LÝ TRÙNG LẶP DỰA TRÊN LỰA CHỌN CỦA ADMIN
                        if (existingPhones.contains(cleanedPhone)) {
                            if ("skip".equals(duplicateHandle)) {
                                errors.add("Dòng " + rowIndex + ": SĐT " + rawPhone + " đã tồn tại (Bỏ qua).");
                                return;
                            } else if ("overwrite".equals(duplicateHandle)) {
                                CrmLead existingLead = crmLeadRepository.findFirstByPhoneNative(cleanedPhone).orElse(null);

                                if (existingLead != null) {
                                    Map<String, Object> customData = existingLead.getCustomData() != null
                                            ? new HashMap<>(existingLead.getCustomData())
                                            : new HashMap<>();

                                    if (!rawName.isEmpty()) existingLead.setFullName(rawName);
                                    if (!rawEmail.isEmpty()) existingLead.setEmail(rawEmail);
                                    if (!rawSchool.isEmpty()) customData.put("raw_school", rawSchool);
                                    if (!rawDemand.isEmpty()) customData.put("raw_demand", rawDemand);
                                    if (!rawNote.isEmpty()) customData.put("raw_note", rawNote);
                                    customData.put("last_imported_at", LocalDateTime.now().toString());

                                    existingLead.setCustomData(customData);
                                    existingLead.setUtmSource(utmSource);

                                    leadsToSave.add(existingLead);
                                    successCount[0]++;
                                } else {
                                    errors.add("Dòng " + rowIndex + ": Lỗi không tìm thấy khách để ghi đè.");
                                }
                                return;
                            }
                        }

                        // 🌟 XỬ LÝ INSERT MỚI
                        Map<String, Object> customData = new HashMap<>();
                        if (!rawSchool.isEmpty()) customData.put("raw_school", rawSchool);
                        if (!rawDemand.isEmpty()) customData.put("raw_demand", rawDemand);
                        if (!rawNote.isEmpty()) customData.put("raw_note", rawNote);
                        customData.put("import_source", "Excel Import");
                        customData.put("import_at", LocalDateTime.now().toString());

                        CrmLead lead = CrmLead.builder()
                                .fullName(rawName)
                                .phone(cleanedPhone)
                                .email(rawEmail.isEmpty() ? null : rawEmail)
                                .pipelineId(pipelineId)
                                .stageId(firstStageId)
                                .utmSource(utmSource)
                                .customData(customData)
                                .assignedTo(null) // Đổ vào ao chung
                                .version(1)
                                .lastInteractionAt(LocalDateTime.now())
                                .build();

                        leadsToSave.add(lead);
                        existingPhones.add(cleanedPhone);
                        successCount[0]++;

                    } catch (Exception e) {
                        errors.add("Dòng " + rowIndex + ": Lỗi định dạng dữ liệu.");
                    }
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {}

            }).sheet().headRowNumber(1).doRead();

            // 🌟 LƯU VÀO DB SAU KHI ĐỌC XONG
            if (!leadsToSave.isEmpty()) {
                crmLeadRepository.saveAll(leadsToSave);
            }

        } catch (Exception e) {
            throw new RuntimeException("Lỗi đọc file Excel: " + e.getMessage());
        }

        return ImportResultResponse.builder()
                .totalRows(totalRows[0])
                .successCount(successCount[0])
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

    @Override
    public ImportAnalyzeResponse analyzeExcelFile(MultipartFile file) {
        Set<String> existingPhones = crmLeadRepository.findAllExistingPhones();

        List<LeadExcelRowDto> validRows = new ArrayList<>();
        List<DuplicateConflictDto> conflictRows = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        // Dùng mảng 1 phần tử để mutate (thay đổi) giá trị bên trong Listener
        final int[] totalRows = {0};

        try {
            EasyExcel.read(file.getInputStream(), new AnalysisEventListener<Map<Integer, String>>() {

                        @Override
                        public void invoke(Map<Integer, String> rowData, AnalysisContext context) {
                            // Lấy số dòng hiện tại (cộng 1 vì index bắt đầu từ 0)
                            int rowIndex = context.readRowHolder().getRowIndex() + 1;
                            totalRows[0]++;

                            try {
                                // getOrDefault(index, default_value) giúp tránh lỗi NullPointerException
                                String rawName = rowData.getOrDefault(0, "").trim();
                                String rawPhone = rowData.getOrDefault(1, "").trim();
                                String rawEmail = rowData.getOrDefault(2, "").trim();
                                String rawSchool = rowData.getOrDefault(3, "").trim();
                                String rawDemand = rowData.getOrDefault(4, "").trim();
                                String rawNote = rowData.getOrDefault(5, "").trim();

                                if (rawName.isEmpty() || rawPhone.isEmpty()) {
                                    errors.add("Dòng " + rowIndex + ": Thiếu Tên hoặc SĐT.");
                                    return; // Bỏ qua dòng này, đi tiếp dòng sau
                                }

                                String cleanedPhone = rawPhone.replaceAll("[^0-9]", "");
                                LeadExcelRowDto rowDataDto = LeadExcelRowDto.builder()
                                        .rawName(rawName).rawPhone(cleanedPhone).rawEmail(rawEmail)
                                        .rawSchool(rawSchool).rawDemand(rawDemand).rawNote(rawNote)
                                        .build();

                                // KIỂM TRA TRÙNG LẶP
                                if (existingPhones.contains(cleanedPhone)) {
                                    CrmLead existingLead = crmLeadRepository.findFirstByPhoneNative(cleanedPhone).orElse(null);
                                    if (existingLead != null) {
                                        String oldName = existingLead.getFullName() != null ? existingLead.getFullName() : "Khách hệ thống";

                                        conflictRows.add(DuplicateConflictDto.builder()
                                                .rowIndex(rowIndex)
                                                .phone(cleanedPhone)
                                                .existingLeadId(existingLead.getId())
                                                .existingName(oldName)
                                                .existingSaleId(existingLead.getAssignedTo())
                                                .excelData(rowDataDto)
                                                .build());
                                    } else {
                                        errors.add("Dòng " + rowIndex + ": SĐT " + rawPhone + " bị trùng lặp nội bộ file.");
                                    }
                                } else {
                                    // KHÁCH MỚI TINH
                                    validRows.add(rowDataDto);
                                    existingPhones.add(cleanedPhone);
                                }

                            } catch (Exception e) {
                                errors.add("Dòng " + rowIndex + ": Lỗi định dạng.");
                            }
                        }

                        @Override
                        public void doAfterAllAnalysed(AnalysisContext context) {
                            // Hook chạy sau khi quét xong file (không cần xử lý gì)
                        }

                    }).sheet()
                    .headRowNumber(1) // Bỏ qua dòng số 1 (Tiêu đề)
                    .doRead();

        } catch (Exception e) {
            throw new RuntimeException("Lỗi đọc file Excel: " + e.getMessage());
        }

        return ImportAnalyzeResponse.builder()
                .totalRows(totalRows[0])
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
                if (dto.getRawSchool() != null && !dto.getRawSchool().isEmpty()) customData.put("raw_school", dto.getRawSchool());
                if (dto.getRawDemand() != null && !dto.getRawDemand().isEmpty()) customData.put("raw_demand", dto.getRawDemand());
                if (dto.getRawNote() != null && !dto.getRawNote().isEmpty()) customData.put("raw_note", dto.getRawNote());

                customData.put("import_source", "Excel Import");
                customData.put("import_at", LocalDateTime.now().toString());

                CrmLead newLead = CrmLead.builder()
                        .fullName(dto.getRawName())
                        .phone(dto.getRawPhone())
                        .email(dto.getRawEmail())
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
                    if (existingLead.getAssignedTo() != null) {
                        continue; // Bỏ qua dòng này, không ghi đè để bảo vệ công sức Sale đang chăm
                    }
                    Map<String, Object> customData = existingLead.getCustomData() != null
                            ? new HashMap<>(existingLead.getCustomData()) : new HashMap<>();

                    LeadExcelRowDto dto = overwriteDto.getNewData();
                    if (dto.getRawName() != null && !dto.getRawName().isEmpty()) existingLead.setFullName(dto.getRawName());
                    if (dto.getRawEmail() != null && !dto.getRawEmail().isEmpty()) existingLead.setEmail(dto.getRawEmail());
                    if (dto.getRawSchool() != null && !dto.getRawSchool().isEmpty()) customData.put("raw_school", dto.getRawSchool());
                    if (dto.getRawDemand() != null && !dto.getRawDemand().isEmpty()) customData.put("raw_demand", dto.getRawDemand());
                    if (dto.getRawNote() != null && !dto.getRawNote().isEmpty()) customData.put("raw_note", dto.getRawNote());

                    customData.put("last_imported_at", LocalDateTime.now().toString());
                    existingLead.setCustomData(customData);
                    existingLead.setUtmSource(request.getUtmSource());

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

    @Override
    @Transactional
    public int revokeStaleLeads(int daysThreshold) {
        LocalDateTime thresholdDate = LocalDateTime.now().minusDays(daysThreshold);

        List<CrmLead> staleLeads = crmLeadRepository.findStaleAssignedLeads(thresholdDate);
        if (staleLeads.isEmpty()) return 0;

        for (CrmLead lead : staleLeads) {
            Long failedSaleId = lead.getAssignedTo();

            // 1. Tước quyền chăm sóc, ném lại vào Ao
            lead.setAssignedTo(null);
            lead.setSlaDeadline(null);

            // 2. Trừ KPI sức chứa của Sale đang ôm
            crmSaleProfileRepository.findByUserId(failedSaleId).ifPresent(profile -> {
                if (profile.getCurrentLeadsCount() != null && profile.getCurrentLeadsCount() > 0) {
                    profile.setCurrentLeadsCount(profile.getCurrentLeadsCount() - 1);
                    crmSaleProfileRepository.save(profile);
                }
            });

            // 3. Ghi Log hệ thống vào Timeline của Khách
            crmActivityRepository.save(CrmActivity.builder()
                    .leadId(lead.getId())
                    .activityType("SYSTEM_LOG")
                    .content("🚨 Tự động thu hồi khách hàng về Ao chung do Sale không có tương tác (Ghi chú/Gọi điện) trong " + daysThreshold + " ngày qua.")
                    .createdBy(null) // Của hệ thống
                    .build());
        }

        crmLeadRepository.saveAll(staleLeads);
        return staleLeads.size();
    }

    @Override
    @Transactional
    public void distributeManualLeads(List<Long> leadIds, Map<Long, Integer> distribution, Long managerId) {
        if (leadIds == null || leadIds.isEmpty() || distribution == null || distribution.isEmpty()) {
            throw new RuntimeException("Dữ liệu đầu vào không hợp lệ.");
        }

        List<CrmLead> leads = crmLeadRepository.findAllById(leadIds);
        int currentLeadIndex = 0;
        int totalDistributed = 0;

        for (Map.Entry<Long, Integer> entry : distribution.entrySet()) {
            Long saleId = entry.getKey();
            Integer count = entry.getValue();

            if (count == null || count <= 0) continue;

            CrmSaleProfile profile = crmSaleProfileRepository.findByUserId(saleId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ Sale #" + saleId));

            int assignedToThisSale = 0;

            while (assignedToThisSale < count && currentLeadIndex < leads.size()) {
                CrmLead lead = leads.get(currentLeadIndex);

                Long oldAssigneeId = lead.getAssignedTo();
                if (oldAssigneeId != null && !oldAssigneeId.equals(saleId)) {
                    // 🌟 FIX BUG 2: TRỪ SỨC CHỨA SALE CŨ BẰNG ATOMIC UPDATE (BỎ TÍNH RAM)
                    crmSaleProfileRepository.updateCapacityAtomic(oldAssigneeId, -1);
                }

                // Giao cho chủ mới
                lead.setAssignedTo(saleId);
                lead.setSlaDeadline(LocalDateTime.now().plusHours(4));

                assignedToThisSale++;
                currentLeadIndex++;
                totalDistributed++;
            }

            // 🌟 FIX BUG 2: CỘNG SỨC CHỨA SALE MỚI BẰNG ATOMIC UPDATE
            if (assignedToThisSale > 0) {
                crmSaleProfileRepository.updateCapacityAtomic(saleId, assignedToThisSale);
            }
        }

        crmLeadRepository.saveAll(leads);

        // Ghi Log Audit
        crmAuditLogRepository.save(CrmAuditLog.builder()
                .actionType("DISTRIBUTE_MANUAL")
                .description("Trưởng phòng đã sử dụng trạm điều phối để chia " + totalDistributed + " khách hàng cho các Sale.")
                .createdBy(managerId)
                .build());
    }
}
