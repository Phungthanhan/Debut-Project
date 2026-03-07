package org.example.goalinproject.disc.admin.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.common.AuditlogService;
import org.example.goalinproject.disc.admin.dto.request.CreateAssessmentMatrixRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateAssessmentMatrixRequest;
import org.example.goalinproject.disc.admin.dto.response.AssessmentMatrixResponse;
import org.example.goalinproject.disc.admin.service.AssessmentMatrixAdminService;
import org.example.goalinproject.entity.AssessmentMatrixMapping;
import org.example.goalinproject.repository.AssessmentMatrixMappingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentMatrixAdminServiceImpl implements AssessmentMatrixAdminService {

    private final AssessmentMatrixMappingRepository matrixRepository;
    private final AuditlogService auditlogService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public AssessmentMatrixResponse createMatrix(Long currentUserId, CreateAssessmentMatrixRequest request) {
        try {
            // 1. Khởi tạo Entity
            AssessmentMatrixMapping mapping = new AssessmentMatrixMapping();
            mapping.setDiscType(request.getDiscType().toUpperCase());
            mapping.setHollandCodePattern(request.getHollandCodePattern().toUpperCase());
            mapping.setExpertAdvice(request.getExpertAdvice());

            // Chuyển List<String> thành chuỗi JSON "[...]" để lưu xuống DB (dạng JSONB)
            String careersJson = objectMapper.writeValueAsString(request.getRecommendedCareers());
            mapping.setRecommendedCareers(careersJson);

            // 2. Lưu Database
            mapping = matrixRepository.save(mapping);

            // 3. Ghi Log Audit
            auditlogService.logAction(currentUserId, "CREATE_ASSESSMENT_MATRIX", "AssessmentMatrixMapping", mapping.getId(), null, mapping);

            // 4. Map Entity -> DTO trả về (Trả về luôn List từ request cho nhẹ, không cần parse lại)
            return AssessmentMatrixResponse.builder()
                    .id(mapping.getId())
                    .discType(mapping.getDiscType())
                    .hollandCodePattern(mapping.getHollandCodePattern())
                    .recommendedCareers(request.getRecommendedCareers())
                    .expertAdvice(mapping.getExpertAdvice())
                    .build();

        } catch (JsonProcessingException e) {
            log.error("Lỗi khi parse danh sách nghề nghiệp thành JSON: ", e);
            throw new RuntimeException("Dữ liệu danh sách nghề nghiệp không hợp lệ");
        }
    }

    // 1. CẬP NHẬT (SỬA)
    @Override
    @Transactional
    public AssessmentMatrixResponse updateMatrix(Long currentUserId, Long id, UpdateAssessmentMatrixRequest request) {
        AssessmentMatrixMapping mapping = matrixRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy cấu hình ma trận với ID: " + id));

        if (request.getDiscType() != null) mapping.setDiscType(request.getDiscType().toUpperCase());
        if (request.getHollandCodePattern() != null) mapping.setHollandCodePattern(request.getHollandCodePattern().toUpperCase());
        if (request.getExpertAdvice() != null) mapping.setExpertAdvice(request.getExpertAdvice());

        if (request.getRecommendedCareers() != null) {
            try {
                mapping.setRecommendedCareers(objectMapper.writeValueAsString(request.getRecommendedCareers()));
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Lỗi format mảng nghề nghiệp");
            }
        }

        mapping = matrixRepository.save(mapping);
        auditlogService.logAction(currentUserId, "UPDATE_ASSESSMENT_MATRIX", "AssessmentMatrixMapping", mapping.getId(), null, mapping);

        return AssessmentMatrixResponse.builder()
                .id(mapping.getId())
                .discType(mapping.getDiscType())
                .hollandCodePattern(mapping.getHollandCodePattern())
                .expertAdvice(mapping.getExpertAdvice())
                // Lưu ý: Tối ưu nhất là lưu lại mảng List<String> vào DTO, ở đây viết nhanh trả về null hoặc parse ngược lại
                .build();
    }

    // 2. XÓA
    @Override
    @Transactional
    public void deleteMatrix(Long currentUserId, Long id) {
        if (!matrixRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy cấu hình ma trận");
        }
        matrixRepository.deleteById(id);
        auditlogService.logAction(currentUserId, "DELETE_ASSESSMENT_MATRIX", "AssessmentMatrixMapping", id, null, null);
    }

    // 3. LẤY DANH SÁCH
    @Override
    public List<AssessmentMatrixMapping> getAllMatrices() {
        // Tạm thời trả về trực tiếp Entity để test nhanh, thực tế nên map sang List<AssessmentMatrixResponse>
        return matrixRepository.findAll();
    }
}