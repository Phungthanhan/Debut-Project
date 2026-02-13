package org.example.goalinproject.interaction_feedback.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.auth.security.SecurityUtils;
import org.example.goalinproject.entity.RefundRequest;
import org.example.goalinproject.entity.StudentProfiles;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.interaction_feedback.enums.RefundType;
import org.example.goalinproject.interaction_feedback.enums.RequestStatus;
import org.example.goalinproject.interaction_feedback.service.RefundService;
import org.example.goalinproject.repository.RefundRequestRepository;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RefundServiceIMPL implements RefundService {
    private final RefundRequestRepository refundRepository;
    private final StudentProfileRepository studentRepository;
    private final UserRepository userRepository; // 👈 1. INJECT USER REPOSITORY

    @Override
    @Transactional
    public RefundRequest create(RefundRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Long userId = user.getId();

        RefundRequest refund = new RefundRequest();

        refund.setRequesterUserId(userId);
        refund.setTransactionId(request.getTransactionId());
        refund.setRequestType(RefundType.COMPLAINT_AFTER_CLASS);
        refund.setReason(request.getReason());
        refund.setStatus(RefundRequest.RefundStatus.SUBMITTED);
        refund.setCreatedAt(LocalDateTime.now());

        return refundRepository.save(refund);
    }

    @Override
    public List<RefundRequest> getMyRefunds() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();
        return refundRepository.findByRequesterUserIdOrderByCreatedAtDesc(user.getId());
    }

    @Override
    public RefundRequest getDetail(Long id) {
        return refundRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu hoàn tiền"));
    }
}
