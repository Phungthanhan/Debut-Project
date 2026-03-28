package org.example.goalinproject.customer_relationship_management.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.customer_relationship_management.dto.request.*;
import org.example.goalinproject.customer_relationship_management.dto.response.*;
import org.example.goalinproject.customer_relationship_management.service.CrmLeadService;
import org.example.goalinproject.customer_relationship_management.enums.LeadStage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CrmLeadServiceImpl implements CrmLeadService {

    private final CrmLeadRepository crmLeadRepository;
    private final CrmActivityRepository crmActivityRepository;
    private final CrmLeadTagRepository crmLeadTagRepository;
    private final CrmStageRepository crmStageRepository;
    private final ObjectMapper objectMapper;
    private final StudentProfileRepository studentProfileRepository;
    private final SystemConfigRepository systemConfigRepository;
    private final CrmLeadSourceRepository crmLeadSourceRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<LeadListResponse> searchLeads(LeadSearchRequest request, Pageable pageable) {
        // Gọi Custom Repository để filter động theo keyword, tag, score...
        return crmLeadRepository.searchLeadsDynamic(request, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public LeadDetailResponse getLeadDetail(Long id) {
        CrmLead lead = crmLeadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng tiềm năng"));

        String leadName = "Khách vãng lai";
        String leadPhone = "Chưa cập nhật";

        if (lead.getStudentId() != null) {
            var profileOpt = studentProfileRepository.findByUserId(lead.getStudentId());
            if (profileOpt.isPresent()) {
                leadName = profileOpt.get().getFullName();
                leadPhone = profileOpt.get().getPhone();
            }
        } else if (lead.getCustomData() != null) {
            // 🌟 VÌ NÓ LÀ MAP RỒI, NÊN LẤY THẲNG LUÔN, KHÔNG CẦN ObjectMapper
            Map<String, Object> data = lead.getCustomData();

            if (data.get("raw_name") != null) {
                leadName = data.get("raw_name").toString();
            }
            if (data.get("raw_phone") != null) {
                leadPhone = data.get("raw_phone").toString();
            }
        }

        return LeadDetailResponse.builder()
                .id(lead.getId())
                .studentId(lead.getStudentId())
                .studentName(leadName)
                .phone(leadPhone)
                .stageId(lead.getStageId())
                .expectedRevenue(lead.getExpectedRevenue())
                .expectedClosingDate(lead.getExpectedClosingDate())
                .assignedTo(lead.getAssignedTo())
                .build();
    }

    @Override
    @Transactional
    public Long createLead(LeadCreateRequest request) {
        CrmStage firstStage = crmStageRepository.findByPipelineIdOrderByOrderIndexAsc(request.getPipelineId())
                .stream().findFirst()
                .orElseThrow(() -> new RuntimeException("Pipeline chưa cấu hình Stage."));

        // 🌟 BỔ SUNG: Kiểm tra nguồn (utm_source) có hợp lệ không
        if (request.getUtmSource() != null && !request.getUtmSource().isEmpty()) {
            crmLeadSourceRepository.findByCode(request.getUtmSource())
                    .orElseThrow(() -> new RuntimeException("Nguồn khách hàng (UTM Source) không hợp lệ. Vui lòng chọn từ danh sách."));
        }

        // 🌟 TẠO MAP THAY VÌ TẠO CHUỖI JSON
        Map<String, Object> rawDataMap = null;
        if (request.getStudentId() == null) {
            rawDataMap = new HashMap<>();
            rawDataMap.put("raw_name", request.getRawName() != null ? request.getRawName() : "Khách chưa rõ tên");
            rawDataMap.put("raw_phone", request.getRawPhone() != null ? request.getRawPhone() : "Chưa có SĐT");
        }

        CrmLead lead = CrmLead.builder()
                .studentId(request.getStudentId())
                .serviceId(request.getServiceId())
                .utmSource(request.getUtmSource()) // Lưu mã code (VD: facebook_ads) xuống
                .pipelineId(request.getPipelineId())
                .stageId(firstStage.getId())
                .customData(rawDataMap)
                .build();

        return crmLeadRepository.save(lead).getId();
    }

    @Override
    @Transactional
    public void updateLeadInfo(Long id, LeadUpdateRequest request) {
        CrmLead lead = crmLeadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Lead"));

        lead.setServiceId(request.getServiceId());
        lead.setExpectedRevenue(request.getExpectedRevenue());
        lead.setExpectedClosingDate(request.getExpectedClosingDate());

        crmLeadRepository.save(lead); // Version tự động tăng nhờ @Version
    }

    @Override
    @Transactional
    public void updateLeadStage(Long id, Long stageId) {
        CrmLead lead = crmLeadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Lead"));

        lead.setStageId(stageId);
        lead.setLastInteractionAt(LocalDateTime.now());
        crmLeadRepository.save(lead);
    }

    @Override
    @Transactional
    public void assignLead(Long id, Long assigneeId) {
        CrmLead lead = crmLeadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Lead"));

        lead.setAssignedTo(assigneeId);
        lead.setSlaDeadline(LocalDateTime.now().plusHours(4)); // Hạn chót 4 tiếng phải phản hồi
        crmLeadRepository.save(lead);
    }

    // 1. Thêm nhật ký chăm sóc
    @Override
    @Transactional
    public void addActivity(Long leadId, ActivityCreateRequest request, Long userId) {
        CrmActivity activity = CrmActivity.builder()
                .leadId(leadId)
                .activityType(request.getActionType())
                .content(request.getDescription())
                .createdBy(userId) // Lấy từ SecurityContext
                .build();
        crmActivityRepository.save(activity);

        // Cập nhật thời gian tương tác cuối cùng cho Lead
        CrmLead lead = crmLeadRepository.findById(leadId).orElseThrow();
        lead.setLastInteractionAt(LocalDateTime.now());
        crmLeadRepository.save(lead);
    }

    // 2. Lấy lịch sử chăm sóc
    @Override
    public List<CrmActivity> getLeadActivities(Long leadId) {
        return crmActivityRepository.findByLeadIdOrderByCreatedAtDesc(leadId);
    }

    // Trong CrmLeadServiceImpl.java

    @Override
    @Transactional
    public void markAsWon(Long leadId) {
        CrmLead lead = crmLeadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead không tồn tại"));

        // Tìm stage thắng cuộc dựa trên Pipeline hiện tại của Lead
        Long wonStageId = crmStageRepository.findWonStageIdByPipeline(lead.getPipelineId())
                .orElseThrow(() -> new RuntimeException("Pipeline này chưa cấu hình bước Thành công"));

        lead.setStageId(wonStageId);
        lead.setLastInteractionAt(LocalDateTime.now());
        crmLeadRepository.save(lead);
    }

    @Override
    @Transactional
    public void markAsLost(Long leadId, LeadLostRequest request) {
        CrmLead lead = crmLeadRepository.findById(leadId)
                .orElseThrow(() -> new RuntimeException("Lead không tồn tại"));

        // Tìm stage thất bại dựa trên Pipeline hiện tại của Lead
        Long lostStageId = crmStageRepository.findLostStageIdByPipeline(lead.getPipelineId())
                .orElseThrow(() -> new RuntimeException("Pipeline này chưa cấu hình bước Thất bại"));

        lead.setStageId(lostStageId);
        lead.setLostReasonId(request.getLostReasonId());
        lead.setLastInteractionAt(LocalDateTime.now());
        crmLeadRepository.save(lead);
    }

    // 5. Gắn Tag
    @Override
    @Transactional
    public void addTag(Long leadId, Long tagId) {
        CrmLeadTag leadTag = CrmLeadTag.builder()
                .leadId(leadId)
                .tagId(tagId)
                .build();
        crmLeadTagRepository.save(leadTag);
    }

    // 6. Gỡ Tag
    @Override
    @Transactional
    public void removeTag(Long leadId, Long tagId) {
        crmLeadTagRepository.deleteByLeadIdAndTagId(leadId, tagId);
    }

    @Override
    @Transactional
    public void createLeadFromSystemEvent(Long studentId, String configKey, String utmSource) {
        // 1. Lấy PipelineId từ cấu hình hệ thống (Ví dụ: "ROUTING_ADVANCED_TEST")
        String pipelineIdStr = systemConfigRepository.findByKey(configKey)
                .map(SystemConfig::getValue)
                .orElseThrow(() -> new RuntimeException("Chưa cấu hình luồng cho sự kiện: " + configKey));

        Long pipelineId = Long.parseLong(pipelineIdStr);

        // 2. Lấy Stage đầu tiên của Pipeline đó
        Long firstStageId = crmStageRepository.findFirstByPipelineIdOrderByOrderIndexAsc(pipelineId)
                .map(CrmStage::getId)
                .orElseThrow(() -> new RuntimeException("Pipeline đích chưa có Stage nào."));

        // 3. Tạo Lead
        CrmLead lead = CrmLead.builder()
                .studentId(studentId)
                .pipelineId(pipelineId)
                .stageId(firstStageId)
                .utmSource(utmSource)
                .version(1)
                .build();

        crmLeadRepository.save(lead);
    }
}