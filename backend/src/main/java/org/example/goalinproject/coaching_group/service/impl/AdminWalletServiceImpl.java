package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.response.AdminWithdrawalResponse;
import org.example.goalinproject.coaching_group.enums.WalletTransactionType;
import org.example.goalinproject.coaching_group.enums.WithdrawalStatus;
import org.example.goalinproject.coaching_group.service.AdminWalletService;
import org.example.goalinproject.entity.UserWallet;
import org.example.goalinproject.entity.WithdrawalRequest;
import org.example.goalinproject.repository.UserWalletRepository;
import org.example.goalinproject.repository.WithdrawalRequestRepository;
import org.springframework.stereotype.Service;
import org.example.goalinproject.coaching_group.dto.request.ApproveWithdrawalRequest;
import org.springframework.transaction.annotation.Transactional;
import org.example.goalinproject.coaching_group.dto.request.RejectWithdrawalRequest;
import org.example.goalinproject.entity.WalletTransaction;
import org.example.goalinproject.repository.WalletTransactionRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminWalletServiceImpl implements AdminWalletService {

    private final WithdrawalRequestRepository withdrawalRequestRepository;
    private final UserWalletRepository userWalletRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    @Override
    public List<AdminWithdrawalResponse> getWithdrawalRequests(String status) {
        log.info("Admin is fetching withdrawal requests. Filter status: {}", status);

        List<WithdrawalRequest> requests;

        // FIX LỖI ÉP KIỂU ENUM: Parse String sang Enum trước khi query
        if (status != null && !status.isBlank()) {
            try {
                WithdrawalStatus enumStatus = WithdrawalStatus.valueOf(status.toUpperCase());
                requests = withdrawalRequestRepository.findByStatusOrderByCreatedAtDesc(enumStatus);
            } catch (IllegalArgumentException e) {
                // Nếu FE truyền nhảm status=XYZ thì ném lỗi
                throw new RuntimeException("Trạng thái lọc không hợp lệ: " + status);
            }
        } else {
            requests = withdrawalRequestRepository.findAllByOrderByCreatedAtDesc();
        }

        return requests.stream().map(req -> {
            Long userId = userWalletRepository.findById(req.getWalletId())
                    .map(UserWallet::getUserId)
                    .orElse(null);

            return AdminWithdrawalResponse.builder()
                    .withdrawId(req.getId())
                    .userId(userId)
                    .amount(req.getAmount())
                    .status(req.getStatus().name()) // Trả về String cho FE
                    .bankName(req.getBankCode())
                    .accountNumber(req.getAccountNumber())
                    .createdAt(req.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Boolean approveWithdrawal(Long withdrawId, ApproveWithdrawalRequest request) {
        log.info("Admin is approving withdrawal request ID: {}", withdrawId);

        WithdrawalRequest withdrawal = withdrawalRequestRepository.findById(withdrawId)
                .orElseThrow(() -> new RuntimeException("Yêu cầu rút tiền không tồn tại"));

        // FIX: So sánh Enum trực tiếp, không qua toString()
        if (withdrawal.getStatus() != WithdrawalStatus.PENDING) {
            throw new RuntimeException("Chỉ có thể duyệt các yêu cầu đang ở trạng thái PENDING.");
        }

        withdrawal.setStatus(WithdrawalStatus.APPROVED);
        withdrawal.setTxRef(request.getTxCode());
        withdrawal.setAdminNote(request.getNote());

        withdrawalRequestRepository.save(withdrawal);
        log.info("Successfully approved withdrawal ID: {}", withdrawId);

        return true;
    }

    @Override
    @Transactional
    public Boolean rejectWithdrawal(Long withdrawId, RejectWithdrawalRequest request) {
        log.info("Admin is REJECTING withdrawal request ID: {}", withdrawId);

        WithdrawalRequest withdrawal = withdrawalRequestRepository.findById(withdrawId)
                .orElseThrow(() -> new RuntimeException("Yêu cầu rút tiền không tồn tại"));

        if (withdrawal.getStatus() != WithdrawalStatus.PENDING) {
            throw new RuntimeException("Chỉ có thể từ chối các yêu cầu đang chờ duyệt.");
        }

        withdrawal.setStatus(WithdrawalStatus.REJECTED);
        withdrawal.setAdminNote("Từ chối: " + request.getReason());
        withdrawalRequestRepository.save(withdrawal);

        // FIX: SỬ DỤNG HÀM CÓ GẮN LOCK ĐỂ CHỐNG LỖI ĐỒNG BỘ (RACE CONDITION)
        UserWallet wallet = userWalletRepository.findWithLockingById(withdrawal.getWalletId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ví của người dùng"));

        wallet.setAvailableCredit(wallet.getAvailableCredit().add(withdrawal.getAmount()));
        userWalletRepository.save(wallet);

        WalletTransaction tx = new WalletTransaction();
        tx.setWalletId(wallet.getId());
        tx.setAmount(withdrawal.getAmount());
        tx.setTransactionType(WalletTransactionType.REFUND);
        tx.setReferenceId(withdrawal.getId());
        tx.setNote("Hoàn tiền do yêu cầu rút bị từ chối. Lý do: " + request.getReason());
        walletTransactionRepository.save(tx);

        log.info("Successfully rejected withdrawal ID: {} and refunded {} to wallet.", withdrawId, withdrawal.getAmount());

        return true;
    }
}