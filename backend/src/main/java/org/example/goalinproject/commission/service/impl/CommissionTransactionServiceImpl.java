package org.example.goalinproject.commission.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.commission.dto.response.AdminTransactionResponse;
import org.example.goalinproject.commission.dto.response.CommissionHistoryResponse;
import org.example.goalinproject.commission.service.CommissionTransactionService;
import org.example.goalinproject.common.response.PagedResponse;
import org.example.goalinproject.entity.CommissionTransaction;
import org.example.goalinproject.repository.CommissionTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommissionTransactionServiceImpl implements CommissionTransactionService {

    private final CommissionTransactionRepository transactionRepository;

    // LƯU Ý: NẾU BẠN CÓ WALLET SERVICE, HÃY INJECT VÀO ĐÂY
    // private final WalletService walletService;

    // =========================================================
    // API 4.4: Lịch sử hoa hồng cá nhân (Cho CTV)
    // =========================================================
    @Override
    public List<CommissionHistoryResponse> getMyCommissions(Long userId) {
        return transactionRepository.findByBeneficiaryUserIdOrderByCreatedAtDesc(userId).stream()
                .map(t -> CommissionHistoryResponse.builder()
                        .orderId(t.getOrderId())
                        .levelFrom(t.getLevelFromBuyer()) // F1 = 1, F2 = 2...
                        .netAmount(t.getNetAmount())
                        .status(t.getStatus())
                        .build())
                .toList();
    }

    // =========================================================
    // API 4.5: Sổ cái toàn hệ thống (Cho Admin)
    // =========================================================
    @Override
    public PagedResponse<AdminTransactionResponse> getAllTransactionsForAdmin(int page, int size) {
        // Lấy phân trang, sắp xếp giao dịch mới nhất lên đầu
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<CommissionTransaction> pageData = transactionRepository.findAll(pageRequest);

        List<AdminTransactionResponse> content = pageData.getContent().stream()
                .map(t -> AdminTransactionResponse.builder()
                        .id(t.getId())
                        .orderId(t.getOrderId())
                        .beneficiaryUserId(t.getBeneficiaryUserId())
                        .levelFrom(t.getLevelFromBuyer())
                        .grossAmount(t.getGrossAmount())
                        .taxDeductedAmount(t.getTaxDeductedAmount())
                        .netAmount(t.getNetAmount())
                        .status(t.getStatus())
                        .createdAt(t.getCreatedAt())
                        .build())
                .toList();

        return PagedResponse.<AdminTransactionResponse>builder()
                .content(content)
                .totalElements(pageData.getTotalElements())
                .build();
    }

    // =========================================================
    // API 4.6: Duyệt trả tiền vào ví (Chuyển PENDING -> SETTLED)
    // =========================================================
    @Override
    @Transactional
    public void settleTransaction(Long transactionId, Long adminId) {
        CommissionTransaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Giao dịch không tồn tại"));

        if ("SETTLED".equals(tx.getStatus())) {
            throw new RuntimeException("Giao dịch này đã được duyệt thanh toán từ trước");
        }

        // 1. Cập nhật trạng thái thành Đã Duyệt
        tx.setStatus("SETTLED");
        transactionRepository.save(tx);

        // 2. 🚀 CHỖ NÀY GỌI HÀM CỘNG TIỀN VÀO VÍ CTV
        /* * walletService.addBalance(
         * tx.getBeneficiaryUserId(),
         * tx.getNetAmount(),
         * "Thanh toán hoa hồng đơn hàng #" + tx.getOrderId()
         * );
         */

        log.info("Admin {} đã duyệt trả {} VNĐ cho User {}", adminId, tx.getNetAmount(), tx.getBeneficiaryUserId());
    }
}
