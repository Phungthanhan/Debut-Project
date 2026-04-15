package org.example.goalinproject.mkt_materials.service;

import org.example.goalinproject.mkt_materials.dto.request.CreateMktMaterialRequest;
import org.example.goalinproject.mkt_materials.dto.response.MktMaterialResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface MktMaterialService {
    MktMaterialResponse createMaterial(CreateMktMaterialRequest request, MultipartFile file, Long adminId);
    Page<MktMaterialResponse> getMaterialsForAffiliate(Pageable pageable);
    Page<MktMaterialResponse> getMaterialsForAdmin(String search, Pageable pageable);
    void toggleStatus(Long id); // Bật/tắt tài liệu
    MktMaterialResponse getById(Long id);
    MktMaterialResponse updateMaterial(Long id, CreateMktMaterialRequest request, MultipartFile file);

    void deleteMaterial(Long id);
}