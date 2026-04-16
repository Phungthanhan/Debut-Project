package org.example.goalinproject.disc.admin.service;

import org.example.goalinproject.disc.admin.dto.request.CreateHollandQuestionRequest;
import org.example.goalinproject.disc.admin.dto.request.UpdateHollandQuestionRequest;
import org.example.goalinproject.disc.admin.dto.response.HollandQuestionResponse;

import java.util.List;

public interface HollandAdminService {
    HollandQuestionResponse createQuestion(Long currentUserId, CreateHollandQuestionRequest request);

    HollandQuestionResponse updateQuestion(Long currentUserId, Long questionId, UpdateHollandQuestionRequest request);

    List<HollandQuestionResponse> getAllQuestions();
}
