package org.example.goalinproject.disc.admin.service;

import org.example.goalinproject.disc.admin.dto.request.CreateAssessmentMatrixRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateAssessmentMatrixRequest;
import org.example.goalinproject.disc.admin.dto.response.AssessmentMatrixResponse;
import org.example.goalinproject.entity.AssessmentMatrixMapping;

import java.util.List;

public interface AssessmentMatrixAdminService {
    AssessmentMatrixResponse createMatrix(Long currentUserId, CreateAssessmentMatrixRequest request);
    AssessmentMatrixResponse updateMatrix(Long currentUserId, Long id, UpdateAssessmentMatrixRequest request);
    void deleteMatrix(Long currentUserId, Long id);
    List<AssessmentMatrixMapping> getAllMatrices();
}
