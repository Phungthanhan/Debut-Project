package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.customer_relationship_management.dto.request.CrmTagRequest;
import org.example.goalinproject.customer_relationship_management.dto.response.CrmTagResponse;
import org.example.goalinproject.customer_relationship_management.service.CrmTagService;
import org.example.goalinproject.entity.CrmTag;
import org.example.goalinproject.repository.CrmTagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CrmTagServiceImpl implements CrmTagService {

    private final CrmTagRepository crmTagRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CrmTagResponse> getAllTagsForManager() {
        return crmTagRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CrmTagResponse> getActiveTagsForSale() {
        return crmTagRepository.findByIsActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Long createTag(CrmTagRequest request) {
        // Kiểm tra trùng Code
        if (crmTagRepository.findByCodeIgnoreCase(request.getCode().trim()).isPresent()) {
            throw new RuntimeException("Mã Tag (Code) này đã tồn tại trong hệ thống!");
        }

        CrmTag tag = CrmTag.builder()
                .code(request.getCode().trim().toUpperCase()) // Ép viết hoa để chuẩn hóa
                .name(request.getName().trim())
                .color(request.getColor() != null ? request.getColor() : "#cbd5e1") // Mặc định màu xám nếu không chọn
                .isActive(true)
                .build();

        return crmTagRepository.save(tag).getId();
    }

    @Override
    @Transactional
    public void updateTag(Long id, CrmTagRequest request) {
        CrmTag tag = crmTagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Nhãn (Tag) này"));

        // Nếu sửa Code, phải kiểm tra xem Code mới có bị trùng với Tag khác không
        if (!tag.getCode().equalsIgnoreCase(request.getCode().trim())) {
            if (crmTagRepository.findByCodeIgnoreCase(request.getCode().trim()).isPresent()) {
                throw new RuntimeException("Mã Tag (Code) mới bị trùng lặp với một Tag khác!");
            }
            tag.setCode(request.getCode().trim().toUpperCase());
        }

        tag.setName(request.getName().trim());
        if (request.getColor() != null) {
            tag.setColor(request.getColor());
        }
        if (request.getIsActive() != null) {
            tag.setIsActive(request.getIsActive());
        }

        crmTagRepository.save(tag);
    }

    @Override
    @Transactional
    public void toggleTagStatus(Long id) {
        CrmTag tag = crmTagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Nhãn (Tag) này"));

        // Đảo ngược trạng thái
        tag.setIsActive(!tag.getIsActive());
        crmTagRepository.save(tag);
    }

    // Hàm phụ trợ Map Data
    private CrmTagResponse mapToResponse(CrmTag tag) {
        return CrmTagResponse.builder()
                .id(tag.getId())
                .code(tag.getCode())
                .name(tag.getName())
                .color(tag.getColor())
                .isActive(tag.getIsActive())
                .createdAt(tag.getCreatedAt())
                .build();
    }
}
