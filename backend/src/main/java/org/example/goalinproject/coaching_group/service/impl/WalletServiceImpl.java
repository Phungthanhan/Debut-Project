package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.response.WalletBalanceResponse;
import org.example.goalinproject.coaching_group.enums.WalletTransactionType;
import org.example.goalinproject.coaching_group.enums.WithdrawalStatus;
import org.example.goalinproject.coaching_group.service.WalletService;
import org.example.goalinproject.entity.UserWallet;
import org.example.goalinproject.repository.UserWalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.goalinproject.coaching_group.dto.response.WalletTransactionResponse;
import org.example.goalinproject.entity.WalletTransaction;
import org.example.goalinproject.repository.WalletTransactionRepository;
import org.example.goalinproject.coaching_group.dto.request.WithdrawRequest;
import org.example.goalinproject.coaching_group.dto.response.WithdrawResponse;
import org.example.goalinproject.entity.WithdrawalRequest;
import org.example.goalinproject.repository.WithdrawalRequestRepository;

import java.util.List;
import java.util.stream.Collectors;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class WalletServiceImpl implements WalletService {

    private final UserWalletRepository userWalletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final WithdrawalRequestRepository withdrawalRequestRepository;

    @Override
    @Transactional
    public WalletBalanceResponse getMyBalance(Long userId) {
        log.info("Fetching wallet balance for user: {}", userId);

        // Gọi hàm getOrCreate để luôn đảm bảo user có ví
        UserWallet wallet = getOrCreateWallet(userId);

        return WalletBalanceResponse.builder()
                .availableCredit(wallet.getAvailableCredit())
                .build();
    }

    @Override
    @Transactional
    public UserWallet getOrCreateWallet(Long userId) {
        return userWalletRepository.findByUserId(userId)
                .orElseGet(() -> {
                    log.info("User {} doesn't have a wallet yet. Creating a new one with 0 balance.", userId);
                    UserWallet newWallet = new UserWallet();
                    newWallet.setUserId(userId);
                    newWallet.setAvailableCredit(BigDecimal.ZERO);
                    return userWalletRepository.save(newWallet);
                });
    }

    @Override
    public List<WalletTransactionResponse> getTransactionHistory(Long userId) {
        log.info("Fetching wallet transaction history for user: {}", userId);

        // 1. Lấy thông tin Ví của user (Dùng luôn hàm getOrCreate đã viết)
        UserWallet wallet = getOrCreateWallet(userId);

        // 2. Query lịch sử giao dịch từ DB
        List<WalletTransaction> transactions = walletTransactionRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId());

        // 3. Map sang DTO trả về cho Frontend
        return transactions.stream().map(tx -> WalletTransactionResponse.builder()
                .id(tx.getId())
                .type(tx.getTransactionType().toString())
                .amount(tx.getAmount())
                .date(tx.getCreatedAt())
                .note(tx.getNote())
                .build()
        ).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public WithdrawResponse requestWithdrawal(Long userId, WithdrawRequest request) {
        log.info("User {} is requesting to withdraw {}", userId, request.getAmount());

        // 1. Validate đầu vào
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Số tiền rút phải lớn hơn 0");
        }

        // (Tùy chọn) Quy định mức rút tối thiểu
        BigDecimal minWithdraw = new BigDecimal("50000"); // 50k
        if (request.getAmount().compareTo(minWithdraw) < 0) {
            throw new RuntimeException("Số tiền rút tối thiểu là 50.000đ");
        }

        // 2. Lấy Ví ra nhưng KHÓA LẠI (Chặn mọi request lấy ví khác cho đến khi hàm này chạy xong)
        UserWallet wallet = userWalletRepository.findByUserIdWithLock(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ví của người dùng"));

        // 3. Kiểm tra số dư
        if (wallet.getAvailableCredit().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Số dư không đủ để thực hiện giao dịch");
        }

        // 4. TRỪ TIỀN NGAY LẬP TỨC (Đóng băng số dư)
        wallet.setAvailableCredit(wallet.getAvailableCredit().subtract(request.getAmount()));
        userWalletRepository.save(wallet);

        // 5. Tạo Request Rút tiền chờ Admin duyệt
        WithdrawalRequest withdrawalRecord = new WithdrawalRequest();
        withdrawalRecord.setWalletId(wallet.getId());
        withdrawalRecord.setAmount(request.getAmount());
        withdrawalRecord.setBankCode(request.getBankName());
        withdrawalRecord.setAccountNumber(request.getAccountNumber());
        withdrawalRecord.setAccountName(request.getAccountName());
        withdrawalRecord.setStatus(WithdrawalStatus.PENDING);

        withdrawalRecord = withdrawalRequestRepository.save(withdrawalRecord);

        // 6. Ghi log giao dịch âm (Transaction History)
        WalletTransaction tx = new WalletTransaction();
        tx.setWalletId(wallet.getId());
        tx.setAmount(request.getAmount().negate()); // Số ÂM
        tx.setTransactionType(WalletTransactionType.WITHDRAWAL);
        tx.setReferenceId(withdrawalRecord.getId()); // Lưu ID của yêu cầu rút để dễ trace
        tx.setNote("Yêu cầu rút tiền về ngân hàng " + request.getBankName() + " (" + request.getAccountNumber() + ")");

        walletTransactionRepository.save(tx);

        log.info("Withdrawal request created with ID: {}. Wallet balance deducted safely.", withdrawalRecord.getId());

        // 7. Trả về
        return WithdrawResponse.builder()
                .withdrawId(withdrawalRecord.getId())
                .status(withdrawalRecord.getStatus().toString())
                .build();
    }
}