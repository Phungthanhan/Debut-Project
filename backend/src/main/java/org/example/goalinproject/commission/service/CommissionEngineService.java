package org.example.goalinproject.commission.service;

import java.math.BigDecimal;

public interface CommissionEngineService {
    void calculateAndDistributeCommission(Long paymentTxnId, Long directReferrerId, BigDecimal orderAmount);
    void revokeCommissionOnRefund(Long paymentTxnId);
}
