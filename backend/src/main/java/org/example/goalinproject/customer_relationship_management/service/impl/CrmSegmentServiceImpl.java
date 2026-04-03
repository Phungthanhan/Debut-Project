package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.dto.request.CrmSegmentRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CrmSegmentResponse;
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
            String leadName = "Khách vãng lai";
            String leadPhone = "Chưa cập nhật";

            // Logic lấy Tên/SĐT (giống hệt hàm getLeadDetail của bác)
            if (lead.getStudentId() != null) {
                var profileOpt = studentProfileRepository.findByUserId(lead.getStudentId());
                if (profileOpt.isPresent()) {
                    leadName = profileOpt.get().getFullName();
                    leadPhone = profileOpt.get().getPhone();
                }
            } else if (lead.getCustomData() != null) {
                Map<String, Object> data = lead.getCustomData();
                if (data.get("raw_name") != null) leadName = data.get("raw_name").toString();
                if (data.get("raw_phone") != null) leadPhone = data.get("raw_phone").toString();
            }

            return LeadPreviewDto.builder()
                    .id(lead.getId())
                    .name(leadName)
                    .phone(leadPhone)
                    .stageId(lead.getStageId())
                    .assignedTo(lead.getAssignedTo())
                    .build();
        }).collect(Collectors.toList());
    }

    private CrmSegmentResponse mapToDto(CrmSegment segment) {
        return CrmSegmentResponse.builder()
                .id(segment.getId())
                .name(segment.getName())
                .description(segment.getDescription())
                .filtersJson(segment.getFiltersJson())
                .isActive(segment.getIsActive())
                .updatedAt(segment.getUpdatedAt())
                .build();
    }
}
