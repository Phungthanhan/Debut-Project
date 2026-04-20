package org.example.goalinproject.disc.admin.service;

import org.example.goalinproject.disc.admin.dto.request.CreateHollandQuestionRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateHollandQuestionRequest;
import org.example.goalinproject.disc.admin.dto.response.HollandQuestionResponse;
import org.example.goalinproject.disc.admin.dto.response.ImportHollandResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface HollandAdminService {
    HollandQuestionResponse createQuestion(Long currentUserId, CreateHollandQuestionRequest request);

    HollandQuestionResponse updateQuestion(Long currentUserId, Long questionId, UpdateHollandQuestionRequest request);

    List<HollandQuestionResponse> getAllQuestions();

    // Thêm 2 hàm mới
    byte[] generateExcelTemplate();

    ImportHollandResponse importExcel(Long currentUserId, MultipartFile file, boolean isOverwrite);
}
