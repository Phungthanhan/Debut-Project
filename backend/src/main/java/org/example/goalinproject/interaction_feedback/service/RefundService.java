package org.example.goalinproject.interaction_feedback.service;

import org.example.goalinproject.entity.RefundRequest;

import java.util.List;

public interface RefundService {
    RefundRequest create(RefundRequest request);
    List<RefundRequest> getMyRefunds();
    RefundRequest getDetail(Long id);
}
