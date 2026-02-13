package org.example.goalinproject.interaction_feedback.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.PaymentTransaction;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.interaction_feedback.service.PaymentTransactionService;
import org.example.goalinproject.repository.PaymentTransactionRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentTransactionServiceIMPL implements PaymentTransactionService {
    private final PaymentTransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Override
    public List<PaymentTransaction> getMyTransactions() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow();
        return transactionRepository.findByStudentUserIdOrderByCreatedAtDesc(user.getId());
    }
}
