package org.example.goalinproject.disc.test.service;

import org.example.goalinproject.disc.test.dto.response.PriceCalculationResponse;

import java.math.BigDecimal;

public interface ClientTestVoucherService {
    PriceCalculationResponse calculatePaymentAmount(Long userId, BigDecimal originalPrice, String code);

}
