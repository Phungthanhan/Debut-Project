package org.example.goalinproject.customer_relationship_management.service.impl;

import com.alibaba
        .excel.EasyExcel;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.dto.request.CrmSegmentRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CrmSegmentResponse;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadExportDto;
import org.example.goalinproject.customer_relationship_management.dto.response.LeadPreviewDto;
import org.example.goalinproject.customer_relationship_management.service.CrmSegmentService;
import org.example.goalinproject.customer_relationship_management.service.utils.CrmLeadSpecifications;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.entity.CrmSegment;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.example.goalinproject.repository.CrmSegmentRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmSegmentServiceImpl implements CrmSegmentService {

    private final CrmSegmentRepository segmentRepository;
    private final CrmLeadRepository leadRepository;
    private final StudentProfileRepository studentProfileRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CrmSegmentResponse> getAllSegments() {
        return segmentRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CrmSegmentResponse getSegmentById(Long id) {
        CrmSegment segment = segmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Segment"));
        return mapToDto(segment);
    }

    @Override
    @Transactional
    public CrmSegmentResponse createSegment(CrmSegmentRequest request) {
        CrmSegment segment = CrmSegment.builder()
                .name(request.getName())
                .description(request.getDescription())
                .filtersJson(request.getFiltersJson())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
        return mapToDto(segmentRepository.save(segment));
    }

    @Override
    @Transactional
    public CrmSegmentResponse updateSegment(Long id, CrmSegmentRequest request) {
        CrmSegment segment = segmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Segment"));

        segment.setName(request.getName());
        segment.setDescription(request.getDescription());
        segment.setFiltersJson(request.getFiltersJson());
        if (request.getIsActive() != null) segment.setIsActive(request.getIsActive());

        return mapToDto(segmentRepository.save(segment));
    }

    @Override
    @Transactional
    public void deleteSegment(Long id) {
        // Có thể bổ sung check xem Segment có đang được gắn vào Campaign nào không trước khi xóa
        segmentRepository.deleteById(id);
    }

    // =========================================================
    // 🌟 API PREVIEW - CHẠY THỬ BỘ LỌC XUỐNG DB
    // =========================================================
    @Override
    @Transactional(readOnly = true)
    public List<LeadPreviewDto> previewSegmentLeads(Map<String, Object> filtersJson) {
        // Dùng JPA Specification để build truy vấn động
        Specification<CrmLead> spec = CrmLeadSpecifications.buildFromFilters(filtersJson);

        // Lấy thử 20 khách hàng đầu tiên thỏa mãn điều kiện
        Page<CrmLead> sampleLeads = leadRepository.findAll(spec, PageRequest.of(0, 20));

        return sampleLeads.getContent().stream().map(lead -> {
            // 🌟 Lấy trực tiếp từ cột cứng (Nhanh và sạch hơn rất nhiều)
            String leadName = lead.getFullName() != null ? lead.getFullName() : "Khách vãng lai";
            String leadPhone = lead.getPhone() != null ? lead.getPhone() : "Chưa cập nhật";

            // Vẫn giữ logic ưu tiên lấy data tươi nhất nếu khách đã là Học viên (có tài khoản)
            if (lead.getStudentId() != null) {
                var profileOpt = studentProfileRepository.findByUserId(lead.getStudentId());
                if (profileOpt.isPresent()) {
                    leadName = profileOpt.get().getFullName();
                    leadPhone = profileOpt.get().getPhone();
                }
            }

            return LeadPreviewDto.builder()
                    .id(lead.getId())
                    .name(leadName)
                    .phone(leadPhone)
                    .stageId(lead.getStageId())
                    .assignedTo(lead.getAssignedTo())
                    .utmSource(lead.getUtmSource())
                    .expectedRevenue(lead.getExpectedRevenue())
                    .createdAt(lead.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }

    private CrmSegmentResponse mapToDto(CrmSegment segment) {
        // 🌟 BƯỚC 1: Dùng Specification có sẵn để build câu query từ JSON của Segment này
        Specification<CrmLead> spec = CrmLeadSpecifications.buildFromFilters(segment.getFiltersJson());

        // 🌟 BƯỚC 2: Gọi repository.count(spec) để đếm số lượng bản ghi thỏa mãn
        // (Hàm này chạy cực nhanh vì nó biên dịch ra "SELECT COUNT(id) FROM crm_leads WHERE ...")
        long totalLeadsInSegment = leadRepository.count(spec);
        return CrmSegmentResponse.builder()
                .id(segment.getId())
                .name(segment.getName())
                .description(segment.getDescription())
                .filtersJson(segment.getFiltersJson())
                .isActive(segment.getIsActive())
                .updatedAt(segment.getUpdatedAt())
                .totalLeads(totalLeadsInSegment) // 🌟 Gắn số lượng vào Respone
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Long> getLeadIdsBySegment(Long segmentId) {
        CrmSegment segment = segmentRepository.findById(segmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Segment"));

        // Tái sử dụng Specification mạnh mẽ mà chúng ta đã viết
        Specification<CrmLead> spec = CrmLeadSpecifications.buildFromFilters(segment.getFiltersJson());

        // Chỉ lấy list ID cho nhẹ RAM
        return leadRepository.findAll(spec).stream()
                .map(CrmLead::getId)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public void exportSegmentToExcel(Long segmentId, HttpServletResponse response) {
        CrmSegment segment = segmentRepository.findById(segmentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Segment"));

        Specification<CrmLead> spec = CrmLeadSpecifications.buildFromFilters(segment.getFiltersJson());
        List<CrmLead> leads = leadRepository.findAll(spec);

        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = java.net.URLEncoder.encode("Tap_Khach_" + segment.getName(), "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

            // 🌟 Dùng EasyExcel (Alibaba) để xuất file siêu tốc, không tràn RAM
            // Bạn cần tạo 1 class DTO Export (VD: LeadExportDto) chứa các field @ExcelProperty("Họ tên"),...
            EasyExcel.write(response.getOutputStream(), LeadExportDto.class)
                    .sheet("Danh sách")
                    .doWrite(mapToExportDtoList(leads));

        } catch (Exception e) {
            throw new RuntimeException("Lỗi xuất file Excel: " + e.getMessage());
        }
    }

    // 🌟 Hàm Map dữ liệu Entity sang Export DTO an toàn (Xử lý Null)
    private List<LeadExportDto> mapToExportDtoList(List<CrmLead> leads) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        return leads.stream().map(lead -> LeadExportDto.builder()
                .id(lead.getId())
                .fullName(lead.getFullName() != null ? lead.getFullName() : "Chưa rõ")
                .phone(lead.getPhone() != null ? lead.getPhone() : "Chưa rõ")
                .email(lead.getEmail() != null ? lead.getEmail() : "")
                .utmSource(lead.getUtmSource() != null ? lead.getUtmSource() : "N/A")
                .expectedRevenue(lead.getExpectedRevenue() != null ? lead.getExpectedRevenue() : java.math.BigDecimal.ZERO)
                .assignedTo(lead.getAssignedTo() != null ? "Sale #" + lead.getAssignedTo() : "Trong Ao")
                .createdAt(lead.getCreatedAt() != null ? lead.getCreatedAt().format(formatter) : "")
                .build()).collect(Collectors.toList());
    }
}
