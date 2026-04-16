package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.CreatePathwayRequest;
import org.example.goalinproject.coaching_group.dto.request.PathwaySessionDto;
import org.example.goalinproject.coaching_group.dto.response.PathwayDetailResponse;
import org.example.goalinproject.coaching_group.service.AdminPathwayService;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.entity.CoachingPathway;
import org.example.goalinproject.entity.PathwaySession;
import org.example.goalinproject.repository.CoachingPathwayRepository;
import org.example.goalinproject.repository.PathwaySessionRepository;
import org.example.goalinproject.repository.SessionBlueprintRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminPathwayServiceImpl implements AdminPathwayService {

    private final CoachingPathwayRepository pathwayRepository;
    private final PathwaySessionRepository pathwaySessionRepository;
    private final SessionBlueprintRepository blueprintRepository;
    private final AuditlogService auditlogService;

    @Override
    @Transactional
    public PathwayDetailResponse createPathway(CreatePathwayRequest request, Long adminId) {
        log.info("Admin is creating a new Coaching Pathway: {}", request.getName());

        // 1. Validate logic cơ bản
        if (request.getMinStudents() > request.getMaxStudents()) {
            throw new RuntimeException("Sĩ số tối thiểu không được lớn hơn tối đa!");
        }
        if (request.getSessions() == null || request.getSessions().size() != request.getTotalSessions()) {
            throw new RuntimeException("Số lượng giáo trình (sessions) truyền lên không khớp với tổng số buổi học (totalSessions)!");
        }

        // 2. Tạo Entity Gói Lộ Trình (CoachingPathway)
        CoachingPathway pathway = CoachingPathway.builder()
                .name(request.getName())
                .targetAgeGroup(request.getTargetAgeGroup())
                .price(request.getPrice())
                .totalSessions(request.getTotalSessions())
                .minStudents(request.getMinStudents())
                .maxStudents(request.getMaxStudents())
                .feedbackFormId(request.getFeedbackFormId())
                .isActive(true)
                .build();

        pathway = pathwayRepository.save(pathway);

        // 3. Lắp ráp các Buổi học (Blueprint) vào Gói này
        List<PathwaySession> pathwaySessions = new ArrayList<>();

        for (PathwaySessionDto sessionDto : request.getSessions()) {
            // Kiểm tra xem Blueprint (Giáo trình) này có thực sự tồn tại dưới DB không
            if (!blueprintRepository.existsById(sessionDto.getBlueprintId())) {
                throw new RuntimeException("Giáo trình (Blueprint ID: " + sessionDto.getBlueprintId() + ") không tồn tại!");
            }

            PathwaySession ps = PathwaySession.builder()
                    .pathwayId(pathway.getId())
                    .blueprintId(sessionDto.getBlueprintId())
                    .sessionIndex(sessionDto.getSessionIndex())
                    .build();

            pathwaySessions.add(ps);
        }

        // Lưu toàn bộ danh sách mapping xuống DB trong 1 lệnh
        pathwaySessionRepository.saveAll(pathwaySessions);
        log.info("Successfully created Pathway ID {} with {} sessions.", pathway.getId(), pathwaySessions.size());

        // 4. Trả về kết quả
        auditlogService.logAction(adminId, "CREATE", "CoachingPathway", pathway.getId(), null, pathway);

        return mapToDetailResponse(pathway, request.getSessions());
    }

    @Override
    public List<PathwayDetailResponse> getAllPathways() {
        // Lấy tất cả các gói
        List<CoachingPathway> pathways = pathwayRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));

        return pathways.stream().map(pathway -> {
            // Với mỗi gói, lấy danh sách các buổi học của nó
            List<PathwaySession> sessions = pathwaySessionRepository.findByPathwayIdOrderBySessionIndexAsc(pathway.getId());

            List<PathwaySessionDto> sessionDtos = sessions.stream().map(s -> {
                PathwaySessionDto dto = new PathwaySessionDto();
                dto.setSessionIndex(s.getSessionIndex());
                dto.setBlueprintId(s.getBlueprintId());
                return dto;
            }).collect(Collectors.toList());

            return mapToDetailResponse(pathway, sessionDtos);
        }).collect(Collectors.toList());
    }

    @Override
    public PathwayDetailResponse getPathwayById(Long id) {
        CoachingPathway pathway = pathwayRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gói lộ trình không tồn tại!"));

        List<PathwaySession> sessions = pathwaySessionRepository.findByPathwayIdOrderBySessionIndexAsc(pathway.getId());

        List<PathwaySessionDto> sessionDtos = sessions.stream().map(s -> {
            PathwaySessionDto dto = new PathwaySessionDto();
            dto.setSessionIndex(s.getSessionIndex());
            dto.setBlueprintId(s.getBlueprintId());
            return dto;
        }).collect(Collectors.toList());

        return mapToDetailResponse(pathway, sessionDtos);
    }

    // Hàm phụ trợ Map Entity ra DTO
    private PathwayDetailResponse mapToDetailResponse(CoachingPathway pathway, List<PathwaySessionDto> sessions) {
        return PathwayDetailResponse.builder()
                .id(pathway.getId())
                .name(pathway.getName())
                .targetAgeGroup(pathway.getTargetAgeGroup())
                .price(pathway.getPrice())
                .totalSessions(pathway.getTotalSessions())
                .minStudents(pathway.getMinStudents())
                .maxStudents(pathway.getMaxStudents())
                .feedbackFormId(pathway.getFeedbackFormId())
                .isActive(pathway.getIsActive())
                .sessions(sessions)
                .build();
    }

    @Override
    @Transactional
    public PathwayDetailResponse updatePathway(Long id, CreatePathwayRequest request, Long adminId) {
        log.info("Admin is updating Coaching Pathway ID: {}", id);

        CoachingPathway pathway = pathwayRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gói lộ trình không tồn tại!"));
        CoachingPathway oldPathway = CoachingPathway.builder().name(pathway.getName()).targetAgeGroup(pathway.getTargetAgeGroup()).minStudents(pathway.getMinStudents()).maxStudents(pathway.getMaxStudents()).build();

        if (request.getMinStudents() > request.getMaxStudents()) {
            throw new RuntimeException("Sĩ số tối thiểu không được lớn hơn tối đa!");
        }

        // 🔥 CHỈ CẬP NHẬT "VÙNG AN TOÀN".
        pathway.setName(request.getName());
        pathway.setTargetAgeGroup(request.getTargetAgeGroup());
        pathway.setMinStudents(request.getMinStudents());
        pathway.setMaxStudents(request.getMaxStudents());
        pathway.setFeedbackFormId(request.getFeedbackFormId());

        pathwayRepository.save(pathway);
        auditlogService.logAction(adminId, "UPDATE", "CoachingPathway", pathway.getId(), oldPathway, pathway);
        // Fetch lại mảng Sessions cũ dưới DB để trả về cho DTO hiển thị
        List<PathwaySession> sessions = pathwaySessionRepository.findByPathwayIdOrderBySessionIndexAsc(pathway.getId());
        List<PathwaySessionDto> sessionDtos = sessions.stream().map(s -> {
            PathwaySessionDto dto = new PathwaySessionDto();
            dto.setSessionIndex(s.getSessionIndex());
            dto.setBlueprintId(s.getBlueprintId());
            return dto;
        }).collect(Collectors.toList());

        return mapToDetailResponse(pathway, sessionDtos);
    }

    @Override
    @Transactional
    public Boolean togglePathwayStatus(Long id, Long adminId) {
        CoachingPathway pathway = pathwayRepository.findById(id).orElseThrow();
        Boolean oldStatus = pathway.getIsActive();

        pathway.setIsActive(!oldStatus);
        pathwayRepository.save(pathway);

        // 🔥 GHI LOG
        auditlogService.logAction(adminId, "TOGGLE_STATUS", "CoachingPathway", pathway.getId(),
                "Active: " + oldStatus, "Active: " + pathway.getIsActive());

        return pathway.getIsActive();
    }
}