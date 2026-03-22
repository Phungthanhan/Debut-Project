package org.example.goalinproject.coaching_group.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class AdminUserWalletViewResponse {
    private BigDecimal currentBalance;
    private List<WalletTransactionResponse> transactions;
}