package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.request.CreateTagRequest;
import org.example.goalinproject.coaching_group.dto.response.TagResponse;
import org.example.goalinproject.coaching_group.service.TagManagementService;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.entity.Tag;
import org.example.goalinproject.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TagManagementServiceImpl implements TagManagementService {

    private final TagRepository tagRepository;
    private final AuditlogService auditlogService;

    @Override
    @Transactional
    public TagResponse createTag(CreateTagRequest request, Long adminId) {
        log.info("Admin is creating a new Tag: {}", request.getTagKey());

        // 1. Chuẩn hóa tag_key (Thường để in hoa và không dấu cách)
        String standardizedKey = request.getTagKey().trim().toUpperCase();

        // 2. Validate trùng lặp
        if (tagRepository.existsByTagKey(standardizedKey)) {
            throw new RuntimeException("Mã Tag (tag_key) này đã tồn tại trong hệ thống.");
        }

        // 3. Tạo Entity bằng Builder cho đồng bộ với dự án
        Tag tag = Tag.builder()
                .tagKey(standardizedKey)
                .tagName(request.getTagName())
                .isSystem(request.getIsSystem() != null ? request.getIsSystem() : false)
                .build();

        // 4. Lưu vào Database
        tag = tagRepository.save(tag);
        auditlogService.logAction(adminId, "CREATE", "Tag", tag.getId(), null, tag);

        // 5. Trả về kết quả
        return TagResponse.builder()
                .id(tag.getId())
                .tagKey(tag.getTagKey())
                .tagName(tag.getTagName())
                .isSystem(tag.getIsSystem())
                .build();
    }

    @Override
    public List<TagResponse> getAllTags() {
        log.info("Admin is fetching all tags");
        return tagRepository.findAll().stream().map(tag ->
                TagResponse.builder()
                        .id(tag.getId())
                        .tagKey(tag.getTagKey())
                        .tagName(tag.getTagName())
                        .isSystem(tag.getIsSystem() != null ? tag.getIsSystem() : false)
                        .build()
        ).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Boolean deleteTag(Long id, Long adminId) {
        log.info("Admin is deleting tag ID: {}", id);

        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Thẻ (Tag) không tồn tại."));

        // Chặn xóa thẻ hệ thống
        if (Boolean.TRUE.equals(tag.getIsSystem())) {
            throw new RuntimeException("Không thể xóa thẻ hệ thống (System Tag) vì sẽ ảnh hưởng đến logic phân loại!");
        }

        try {
            auditlogService.logAction(adminId, "DELETE", "Tag", id, tag, null);
            tagRepository.delete(tag);
            return true;
        } catch (Exception e) {
            // Bắt lỗi khóa ngoại (Foreign Key) nếu thẻ này đang được gắn vào Blueprint hoặc Hồ sơ học sinh
            log.error("Error deleting tag ID {}: {}", id, e.getMessage());
            throw new RuntimeException("Không thể xóa! Thẻ này đang được sử dụng làm điều kiện trong Mẫu Buổi học (Blueprint) hoặc đã được gắn cho Học viên.");
        }
    }
}