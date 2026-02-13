package org.example.goalinproject.interaction_feedback.service;

import org.example.goalinproject.entity.PaymentTransaction;

import java.util.List;

public interface PaymentTransactionService {
    List<PaymentTransaction> getMyTransactions();
}
