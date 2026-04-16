package org.example.goalinproject.mkt_materials.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.media.service.FileStorageService;
import org.example.goalinproject.entity.MarketingMaterial;
import org.example.goalinproject.mkt_materials.dto.request.CreateMktMaterialRequest;
import org.example.goalinproject.mkt_materials.dto.response.MktMaterialResponse;
import org.example.goalinproject.mkt_materials.enums.MaterialStatus;
import org.example.goalinproject.mkt_materials.enums.MaterialType; // Đã thêm Import Enum
import org.example.goalinproject.repository.MarketingMaterialRepository;
import org.example.goalinproject.mkt_materials.service.MktMaterialService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class MktMaterialServiceImpl implements MktMaterialService {

    private final MarketingMaterialRepository repository;
    private final FileStorageService fileStorageService; // Xử lý upload qua Cloudinary

    @Override
    @Transactional
    public MktMaterialResponse createMaterial(CreateMktMaterialRequest request, MultipartFile file, Long adminId) {
        String fileUrl = null;

        // 1. CHẶT LOGIC UPLOAD: Dùng == để so sánh Enum
        if (request.getType() != MaterialType.SAMPLE_POST && file != null && !file.isEmpty()) {
            fileUrl = fileStorageService.uploadFile(file, "mkt_materials");
        }

        // 2. KHỞI TẠO ENTITY
        MarketingMaterial material = MarketingMaterial.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                // Chỉ lưu text nếu type là SAMPLE_POST
                .contentText(request.getType() == MaterialType.SAMPLE_POST ? request.getContentText() : null)
                .type(request.getType())
                .fileUrl(fileUrl)
                .status(MaterialStatus.ACTIVE)
                .createdBy(adminId)
                .build();

        material = repository.save(material);
        return mapToResponse(material);
    }

    @Override
    public Page<MktMaterialResponse> getMaterialsForAffiliate(Pageable pageable) {
        // Affiliate chỉ nhìn thấy tài liệu ACTIVE
        return repository.findByStatusOrderByCreatedAtDesc(MaterialStatus.ACTIVE, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<MktMaterialResponse> getMaterialsForAdmin(String search, Pageable pageable) {
        if (search != null && !search.isBlank()) {
            return repository.findByTitleContainingIgnoreCase(search, pageable).map(this::mapToResponse);
        }
        return repository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    @Transactional
    public void toggleStatus(Long id) {
        MarketingMaterial material = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài nguyên truyền thông!"));

        material.setStatus(material.getStatus() == MaterialStatus.ACTIVE ?
                MaterialStatus.INACTIVE : MaterialStatus.ACTIVE);
        repository.save(material);
    }

    @Override
    public MktMaterialResponse getById(Long id) {
        MarketingMaterial material = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài nguyên truyền thông!"));
        return mapToResponse(material);
    }

    @Override
    @Transactional
    public MktMaterialResponse updateMaterial(Long id, CreateMktMaterialRequest request, MultipartFile file) {
        MarketingMaterial material = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài nguyên truyền thông để cập nhật!"));

        // Cập nhật thông tin cơ bản
        material.setTitle(request.getTitle());
        material.setDescription(request.getDescription());
        material.setType(request.getType());

        // LOGIC VALIDATE TYPE: Chống rác dữ liệu, so sánh chuẩn Enum
        if (request.getType() == MaterialType.SAMPLE_POST) {
            // Nếu đổi sang dạng text -> Lưu text, xóa url file cũ đi
            material.setContentText(request.getContentText());
            material.setFileUrl(null);
        } else {
            // Nếu đổi sang dạng file -> Clear text đi
            material.setContentText(null);

            // Nếu Admin có chọn file mới -> Upload lên Cloudinary và ghi đè url
            if (file != null && !file.isEmpty()) {
                String newFileUrl = fileStorageService.uploadFile(file, "mkt_materials");
                material.setFileUrl(newFileUrl);
            }
            // (Nếu file null, tức là Admin không đổi file mới -> Giữ nguyên fileUrl cũ trong Database)
        }

        MarketingMaterial updatedMaterial = repository.save(material);
        return mapToResponse(updatedMaterial);
    }

    @Override
    @Transactional
    public void deleteMaterial(Long id) {
        MarketingMaterial material = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài nguyên để xóa!"));

        // (Tùy chọn) Xóa file vật lý trên Cloudinary nếu FileStorageService của bạn có hỗ trợ
        // if (material.getFileUrl() != null) {
        //     fileStorageService.deleteFile(material.getFileUrl());
        // }

        repository.delete(material);
    }

    private MktMaterialResponse mapToResponse(MarketingMaterial entity) {
        return MktMaterialResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .contentText(entity.getContentText())
                .type(entity.getType())
                .status(entity.getStatus())
                .fileUrl(entity.getFileUrl())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}