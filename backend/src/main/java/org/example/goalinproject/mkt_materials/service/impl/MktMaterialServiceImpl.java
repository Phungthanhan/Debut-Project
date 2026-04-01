package org.example.goalinproject.mkt_materials.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.media.service.FileStorageService;
import org.example.goalinproject.entity.MarketingMaterial;
import org.example.goalinproject.mkt_materials.dto.request.CreateMktMaterialRequest;
import org.example.goalinproject.mkt_materials.dto.response.MktMaterialResponse;
import org.example.goalinproject.mkt_materials.enums.MaterialStatus;
import org.example.goalinproject.repository.MarketingMaterialRepository;
import org.example.goalinproject.mkt_materials.service.MktMaterialService;
// Import CloudinaryService của team bạn vào đây
// import org.example.goalinproject.common.storage.CloudinaryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class MktMaterialServiceImpl implements MktMaterialService {

    private final MarketingMaterialRepository repository;
    private final FileStorageService fileStorageService;
    // Inject service cloudinary của team vào
    // private final CloudinaryService cloudinaryService;

    @Override
    public MktMaterialResponse createMaterial(CreateMktMaterialRequest request, MultipartFile file, Long adminId) {
        String fileUrl = null;
        if (file != null && !file.isEmpty()) {
            // Lưu vào thư mục "mkt_materials" trên Cloudinary
            fileUrl = fileStorageService.uploadFile(file, "mkt_materials");
        }

        // 2. CHỈ LƯU ĐƯỜNG LINK (fileUrl) VÀO DATABASE
        MarketingMaterial material = MarketingMaterial.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .contentText(request.getContentText())
                .type(request.getType())
                .fileUrl(fileUrl) // <--- LƯU CHUỖI URL VÀO ĐÂY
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
    public void toggleStatus(Long id) {
        MarketingMaterial material = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài liệu MKT"));

        material.setStatus(material.getStatus() == MaterialStatus.ACTIVE ?
                MaterialStatus.INACTIVE : MaterialStatus.ACTIVE);
        repository.save(material);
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
    @Override
    public MktMaterialResponse getById(Long id) {
        MarketingMaterial material = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài liệu MKT"));
        return mapToResponse(material);
    }
}