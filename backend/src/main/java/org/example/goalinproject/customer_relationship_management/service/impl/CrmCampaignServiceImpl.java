package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.customer_relationship_management.dto.request.CrmCampaignSaveRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CampaignChartDto;
import org.example.goalinproject.customer_relationship_management.enums.TriggerType;
import org.example.goalinproject.customer_relationship_management.service.CrmCampaignService;
import org.example.goalinproject.entity.CrmAutomationCampaign;
import org.example.goalinproject.entity.CrmAutomationNode;
import org.example.goalinproject.repository.CrmAutomationCampaignRepository;
import org.example.goalinproject.repository.CrmAutomationNodeRepository;
import org.example.goalinproject.repository.CrmMarketingInteractionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrmCampaignServiceImpl implements CrmCampaignService {

    private final CrmAutomationCampaignRepository campaignRepository;
    private final CrmAutomationNodeRepository nodeRepository;
    private final CrmMarketingInteractionRepository interactionRepository;

    @Override
    public List<Map<String, Object>> getAllCampaigns() {
        // Có thể custom lại DTO response cho đẹp, ở đây mình dùng Map cho nhanh
        return campaignRepository.findAll().stream().map(c -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("name", c.getName());
            map.put("isActive", c.getIsActive());
            map.put("triggerType", c.getTriggerType());
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getCampaignDetail(Long id) {
        CrmAutomationCampaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Campaign"));

        List<CrmAutomationNode> nodes = nodeRepository.findByCampaignId(id);

        Map<String, Object> response = new HashMap<>();
        response.put("campaign", campaign);
        response.put("nodes", nodes); // Frontend sẽ nhận cục này để tự nối lại sơ đồ
        return response;
    }

    // =========================================================================
    // 🌟 THUẬT TOÁN LƯU SƠ ĐỒ MẠNG NHỆN (KHÔNG DÙNG RELATION)
    // =========================================================================
    @Override
    @Transactional
    public Map<String, Object> saveCampaign(CrmCampaignSaveRequest request) {
        // BƯỚC 1: Lưu Campaign trước để lấy ID thực tế
        CrmAutomationCampaign campaign = CrmAutomationCampaign.builder()
                .name(request.getName())
                .description(request.getDescription())
                .triggerType(TriggerType.valueOf(request.getTriggerType()))
                .triggerCondition(request.getTriggerCondition())
                .exitSegmentId(request.getExitSegmentId())
                .isActive(false) // Mặc định tạo xong là chưa chạy
                .build();
        campaign = campaignRepository.save(campaign);

        // Chạy hàm phụ trợ để xử lý đống Nodes
        processAndSaveNodes(campaign, request);

        return getCampaignDetail(campaign.getId());
    }

    @Override
    @Transactional
    public Map<String, Object> updateCampaign(Long id, CrmCampaignSaveRequest request) {
        CrmAutomationCampaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Campaign"));

        // Cập nhật thông tin cơ bản
        campaign.setName(request.getName());
        campaign.setDescription(request.getDescription());
        campaign.setTriggerType(TriggerType.valueOf(request.getTriggerType()));
        campaign.setTriggerCondition(request.getTriggerCondition());
        campaign.setExitSegmentId(request.getExitSegmentId());

        // Xóa sạch Nodes cũ của Campaign này đi (Vì sơ đồ đã thay đổi, update từng cái cực kỳ phức tạp)
        nodeRepository.deleteByCampaignId(id);

        // Chạy lại hàm xử lý đống Nodes mới
        processAndSaveNodes(campaign, request);

        return getCampaignDetail(campaign.getId());
    }

    @Override
    @Transactional
    public Map<String, Object> toggleCampaign(Long id, Boolean isActive) {
        CrmAutomationCampaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Campaign"));
        campaign.setIsActive(isActive);
        campaignRepository.save(campaign);
        return Map.of("message", isActive ? "Đã bật chiến dịch" : "Đã tắt chiến dịch", "isActive", isActive);
    }

    @Override
    public Map<String, Object> getCampaignPerformance(Long id) {
        // TODO: Chỗ này sau bác query count từ bảng `crm_automation_enrollments`
        // Tạm thời trả về Mock data
        return Map.of(
                "campaignId", id,
                "totalEnrolled", 150,
                "currentlyWaiting", 45,
                "completed", 100,
                "failed", 5
        );
    }

    // =========================================================================
    // HÀM PRIVATE XỬ LÝ LOGIC MAPPING ID CỦA NODE
    // =========================================================================
    private void processAndSaveNodes(CrmAutomationCampaign campaign, CrmCampaignSaveRequest request) {
        if (request.getNodes() == null || request.getNodes().isEmpty()) {
            return;
        }

        // BƯỚC 2: Chuyển DTO thành Entity và Lưu Lần 1 (Chưa có nextNodeId)
        List<CrmAutomationNode> nodesToSave = request.getNodes().stream().map(dto -> {
            CrmAutomationNode node = new CrmAutomationNode();
            node.setCampaignId(campaign.getId());
            node.setFrontendId(dto.getFrontendId()); // GIỮ LẠI ID GIẢ TỪ FRONTEND
            node.setName(dto.getName());
            node.setNodeType(dto.getNodeType());
            node.setConfigJson(dto.getConfigJson());
            return node;
        }).collect(Collectors.toList());

        // SaveAll Lần 1: Lúc này các node đã có `id` thực tế trong Database
        List<CrmAutomationNode> savedNodes = nodeRepository.saveAll(nodesToSave);

        // BƯỚC 3: Tạo "Từ điển" tra cứu (Map) giữa frontendId (Key) và id thực tế (Value)
        Map<String, Long> frontendIdToRealIdMap = new HashMap<>();
        for (CrmAutomationNode node : savedNodes) {
            frontendIdToRealIdMap.put(node.getFrontendId(), node.getId());
        }

        // BƯỚC 4: Duyệt lại mảng DTO ban đầu để móc nối nextNodeId dựa vào từ điển
        for (CrmCampaignSaveRequest.CampaignNodeDto dto : request.getNodes()) {
            // Tìm lại node thực tế tương ứng trong DB
            Long currentRealId = frontendIdToRealIdMap.get(dto.getFrontendId());
            CrmAutomationNode realNode = savedNodes.stream()
                    .filter(n -> n.getId().equals(currentRealId))
                    .findFirst().orElseThrow();

            // Cập nhật nextNodeId
            if (dto.getNextFrontendNodeId() != null) {
                realNode.setNextNodeId(frontendIdToRealIdMap.get(dto.getNextFrontendNodeId()));
            }
            // Cập nhật falseNextNodeId (nếu có)
            if (dto.getFalseNextFrontendNodeId() != null) {
                realNode.setFalseNextNodeId(frontendIdToRealIdMap.get(dto.getFalseNextFrontendNodeId()));
            }
        }

        // SaveAll Lần 2: Cập nhật lại các mối nối vào DB
        nodeRepository.saveAll(savedNodes);

        // BƯỚC 5: Móc nối Entry Node cho Campaign
        if (request.getEntryFrontendNodeId() != null) {
            Long entryRealId = frontendIdToRealIdMap.get(request.getEntryFrontendNodeId());
            campaign.setEntryNodeId(entryRealId);
            campaignRepository.save(campaign); // Lưu lại Campaign
        }
    }

    @Override
    @Transactional
    public Map<String, Object> cloneCampaign(Long originalCampaignId) {
        // 1. Lấy Campaign gốc
        CrmAutomationCampaign originalCampaign = campaignRepository.findById(originalCampaignId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Chiến dịch gốc"));

        // 2. Tạo Campaign mới (Nhân bản thông tin)
        // 2. Tạo Campaign mới (Nhân bản thông tin)
        CrmAutomationCampaign newCampaign = CrmAutomationCampaign.builder()
                .name(originalCampaign.getName() + " (Bản sao)")
                .description(originalCampaign.getDescription())
                .triggerType(originalCampaign.getTriggerType())
                .triggerCondition(originalCampaign.getTriggerCondition())
                .exitSegmentId(originalCampaign.getExitSegmentId()) // 🌟 NHÂN BẢN TRƯỜNG MỚI
                .isActive(false)
                .build();
        newCampaign = campaignRepository.save(newCampaign);

        // 3. Lấy toàn bộ Node của Campaign cũ
        List<CrmAutomationNode> oldNodes = nodeRepository.findByCampaignId(originalCampaignId);
        if (oldNodes.isEmpty()) {
            return getCampaignDetail(newCampaign.getId()); // Nếu không có Node thì trả về luôn
        }

        // 4. Tạo các Node mới và dùng Map để theo dõi (Old ID -> New Node)
        Map<Long, CrmAutomationNode> idMapping = new HashMap<>();
        List<CrmAutomationNode> newNodes = new ArrayList<>();

        for (CrmAutomationNode oldNode : oldNodes) {
            CrmAutomationNode newNode = new CrmAutomationNode();
            newNode.setCampaignId(newCampaign.getId());
            newNode.setNodeType(oldNode.getNodeType());
            // Copy chuỗi JSON sang
            newNode.setConfigJson(oldNode.getConfigJson());

            // Lưu lại để có ID mới
            newNode = nodeRepository.save(newNode);

            idMapping.put(oldNode.getId(), newNode);
            newNodes.add(newNode);
        }

        // 5. Quét lại các Node mới để cập nhật các mối nối (Next / False Next) sang bộ ID mới
        for (CrmAutomationNode oldNode : oldNodes) {
            CrmAutomationNode newNode = idMapping.get(oldNode.getId());

            if (oldNode.getNextNodeId() != null) {
                newNode.setNextNodeId(idMapping.get(oldNode.getNextNodeId()).getId());
            }
            if (oldNode.getFalseNextNodeId() != null) {
                newNode.setFalseNextNodeId(idMapping.get(oldNode.getFalseNextNodeId()).getId());
            }
            // Update lại DB
            nodeRepository.save(newNode);
        }

        // 6. Cập nhật lại Entry Node (Cổng vào) cho Campaign mới
        if (originalCampaign.getEntryNodeId() != null) {
            newCampaign.setEntryNodeId(idMapping.get(originalCampaign.getEntryNodeId()).getId());
            campaignRepository.save(newCampaign);
        }

        log.info("✅ Đã nhân bản thành công Campaign ID {} thành Campaign ID {}", originalCampaignId, newCampaign.getId());
        return getCampaignDetail(newCampaign.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CampaignChartDto> getCampaignAnalyticsChart(Long campaignId, LocalDate startDate, LocalDate endDate) {

        // Đặt giờ: Bắt đầu từ 00:00:00 của startDate đến 23:59:59 của endDate
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        List<Object[]> results = interactionRepository.getCampaignAnalyticsChart(campaignId, start, end);

        // Chuyển List<Object[]> của Native SQL sang List<DTO> cho đẹp
        return results.stream().map(row -> {
            return CampaignChartDto.builder()
                    .date(row[0].toString()) // CAST(interacted_at AS DATE) trả về Date, toString ra "YYYY-MM-DD"
                    .delivered(((Number) row[1]).intValue())
                    .opens(((Number) row[2]).intValue())
                    .clicks(((Number) row[3]).intValue())
                    .failed(((Number) row[4]).intValue())
                    .build();
        }).collect(Collectors.toList());
    }
}
