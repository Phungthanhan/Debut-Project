package org.example.goalinproject.disc.test.service;

import org.example.goalinproject.disc.test.dto.request.SubmitHollandTestRequest;
import org.example.goalinproject.disc.test.dto.response.HollandQuestionClientResponse;
import org.example.goalinproject.disc.test.dto.response.HollandSessionResponse;
import org.example.goalinproject.disc.test.dto.response.HollandSubmitResponse;

import java.util.List;

public interface ClientHollandService {
    HollandSessionResponse startSession(Long userId, Long discAttemptId);

    List<HollandQuestionClientResponse> getActiveQuestions();

    // Thêm hàm này
    HollandSubmitResponse submitTest(Long userId, Long attemptId, SubmitHollandTestRequest request);

}