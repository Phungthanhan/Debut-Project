package org.example.goalinproject.finance.service;

import org.example.goalinproject.finance.dto.StudentTransactionDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentFinanceService {
    Page<StudentTransactionDto> getMySuccessfulTransactions(Long userId, Pageable pageable);
}