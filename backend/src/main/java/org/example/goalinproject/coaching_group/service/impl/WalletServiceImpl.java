package org.example.goalinproject.coaching_group.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.coaching_group.dto.response.WalletBalanceResponse;
import org.example.goalinproject.coaching_group.enums.WalletTransactionType;
import org.example.goalinproject.coaching_group.enums.WithdrawalStatus;
import org.example.goalinproject.coaching_group.service.WalletService;
import org.example.goalinproject.common.notification.enums.NotificationChannel;
import org.example.goalinproject.common.notification.enums.NotificationType;
import org.example.goalinproject.common.notification.payload.NotificationPayloads;
import org.example.goalinproject.common.notification.service.NotificationFacadeService;
import org.example.goalinproject.disc.test.service.PaymentService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.goalinproject.coaching_group.dto.response.WalletTransactionResponse;
import org.example.goalinproject.coaching_group.dto.request.WithdrawRequest;
import org.example.goalinproject.coaching_group.dto.response.WithdrawResponse;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j // Khuyến nghị thêm để ghi log
public class WalletServiceImpl implements WalletService {

    private final UserWalletRepository userWalletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final WithdrawalRequestRepository withdrawalRequestRepository;
    private final WalletOtpRepository walletOtpRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;

    // 🌟 1. THAY THẾ EmailService BẰNG NotificationFacadeService
    private final NotificationFacadeService notificationFacadeService;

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

        WalletOtp activeOtp = walletOtpRepository.findFirstByUserIdAndIsUsedFalseOrderByExpiryTimeDesc(userId)
                .orElseThrow(() -> new RuntimeException("Bạn chưa yêu cầu mã OTP. Vui lòng bấm 'Gửi mã OTP' trước."));

        if (activeOtp.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã OTP đã hết hạn (quá 5 phút). Vui lòng yêu cầu mã mới.");
        }

        if (!activeOtp.getOtpCode().equals(request.getOtp())) {
            throw new RuntimeException("Mã OTP không chính xác.");
        }

        activeOtp.setUsed(true);
        walletOtpRepository.save(activeOtp);

        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Số tiền rút phải lớn hơn 0");
        }

        BigDecimal minWithdraw = new BigDecimal("50000"); // 50k
        if (request.getAmount().compareTo(minWithdraw) < 0) {
            throw new RuntimeException("Số tiền rút tối thiểu là 50.000đ");
        }

        UserWallet wallet = userWalletRepository.findByUserIdWithLock(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ví của người dùng"));

        if (wallet.getAvailableCredit().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Số dư không đủ để thực hiện giao dịch");
        }

        wallet.setAvailableCredit(wallet.getAvailableCredit().subtract(request.getAmount()));
        userWalletRepository.save(wallet);

        WithdrawalRequest withdrawalRecord = new WithdrawalRequest();
        withdrawalRecord.setWalletId(wallet.getId());
        withdrawalRecord.setAmount(request.getAmount());
        withdrawalRecord.setBankCode(request.getBankName());
        withdrawalRecord.setAccountNumber(request.getAccountNumber());
        withdrawalRecord.setAccountName(request.getAccountName());
        withdrawalRecord.setStatus(WithdrawalStatus.PENDING);

        withdrawalRecord = withdrawalRequestRepository.save(withdrawalRecord);

        log.info("Lệnh rút tiền ID: {}. Đã đóng băng {} thành công.", withdrawalRecord.getId(), request.getAmount());

        return WithdrawResponse.builder()
                .withdrawId(withdrawalRecord.getId())
                .status(withdrawalRecord.getStatus().toString())
                .build();
    }

    @Override
    @Transactional
    public void sendWithdrawalOtp(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng."));

        StudentProfiles studentProfiles = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Học viên không tồn tại."));

        // 1. Sinh random 6 số (VD: 048291)
        String otp = String.format("%06d", new java.util.Random().nextInt(999999));

        // 2. Lưu vào Database
        WalletOtp walletOtp = new WalletOtp();
        walletOtp.setUserId(userId);
        walletOtp.setOtpCode(otp);
        walletOtp.setExpiryTime(LocalDateTime.now().plusMinutes(5)); // Mã sống được 5 phút
        walletOtpRepository.save(walletOtp);

        // 🌟 3. ĐÓNG GÓI BẰNG PAYLOAD CHUẨN VÀ GỬI VÀO QUEUE BẰNG FACADE
        try {
            // 🔥 ĐÃ SỬA: Thay Map bằng OtpPayload
            NotificationPayloads.OtpPayload payload = new NotificationPayloads.OtpPayload(
                    studentProfiles.getFullName(),
                    otp
            );

            // Dùng EMAIL_ONLY vì OTP bảo mật không nên hiện ở chuông Web (đề phòng nhìn trộm)
            notificationFacadeService.sendNotification(
                    user.getId(),
                    "🔒 [Goalin] Mã xác thực rút tiền",
                    "Bạn vừa có yêu cầu rút tiền. Mã OTP của bạn là: " + otp + ". Mã này có hiệu lực 5 phút.",
                    null,
                    NotificationType.WALLET_WITHDRAWAL_OTP, // 🔥 ĐÃ SỬA: Dùng đúng Enum Tài chính
                    NotificationChannel.EMAIL_ONLY,
                    payload // 🔥 ĐÃ SỬA: Truyền object vào đây
            );
            log.info("Đã đẩy email chứa mã OTP rút tiền vào Queue cho User ID: {}", userId);
        } catch (Exception e) {
            log.error("Lỗi khi đẩy email OTP vào Queue cho User ID {}: {}", userId, e.getMessage());
        }
    }


    // ==========================================
    // THÊM MỚI: HÀM HOÀN TIỀN VÀO VÍ (REFUND)
    // ==========================================
    @Override
    @Transactional
    public void refundToWallet(Long userId, BigDecimal amount, String note, Long referenceId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return;

        // 1. Lấy ví của user (Dùng hàm có sẵn, nếu chưa có tự tạo)
        UserWallet wallet = getOrCreateWallet(userId);

        // 2. Cộng tiền vào số dư khả dụng
        wallet.setAvailableCredit(wallet.getAvailableCredit().add(amount));
        userWalletRepository.save(wallet);

        // 3. Ghi log lịch sử biến động (Số DƯƠNG)
        WalletTransaction tx = new WalletTransaction();
        tx.setWalletId(wallet.getId());
        tx.setAmount(amount); // Số tiền dương (+)
        tx.setTransactionType(WalletTransactionType.REFUND); // Khớp với Frontend của bạn
        tx.setReferenceId(referenceId); // Lưu ID của Lớp học để sau này dễ đối soát
        tx.setNote(note);

        walletTransactionRepository.save(tx);

        log.info("Đã hoàn {} VNĐ vào ví của User ID {} (Reference ID: {})", amount, userId, referenceId);
    }
    @Override
    public List<Map<String, Object>> getMyWithdrawalRequests(Long userId) {
        UserWallet wallet = getOrCreateWallet(userId);

        List<WithdrawalRequest> requests = withdrawalRequestRepository.findAll().stream()
                .filter(r -> r.getWalletId().equals(wallet.getId()))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .collect(Collectors.toList());

        List<Map<String, Object>> result = new ArrayList<>();
        for(WithdrawalRequest req : requests) {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", req.getId());
            map.put("amount", req.getAmount());
            map.put("status", req.getStatus().toString());
            map.put("createdAt", req.getCreatedAt());
            map.put("adminNote", req.getAdminNote());
            map.put("bankInfo", req.getBankCode() + " - " + req.getAccountNumber());

            // 🔥 TRẢ VỀ CÁC TRƯỜNG CHỨNG TỪ NẾU ĐÃ DUYỆT
            map.put("transactionCode", req.getTransactionCode());
            map.put("receiptUrl", req.getReceiptUrl());

            result.add(map);
        }
        return result;
    }

    @Override
    @Transactional
    public void deductBalance(Long userId, BigDecimal amount, Long referenceId, String note) {
        // 1. Lấy ví của user (Giả sử hàm này trả về UserWallet có availableCredit là BigDecimal)
        UserWallet wallet = getOrCreateWallet(userId);

        // 2. Kiểm tra số dư bằng compareTo
        // compareTo trả về -1 nếu nhỏ hơn, 0 nếu bằng, 1 nếu lớn hơn
        if (wallet.getAvailableCredit().compareTo(amount) < 0) {
            throw new RuntimeException("Số dư trong ví không đủ để thanh toán!");
        }

        wallet.setAvailableCredit(wallet.getAvailableCredit().subtract(amount));
        userWalletRepository.save(wallet);

        WalletTransaction tx = new WalletTransaction();

        tx.setWalletId(wallet.getId());
        tx.setAmount(amount.negate());
        tx.setTransactionType(WalletTransactionType.PAYMENT);
        tx.setReferenceId(referenceId);
        tx.setNote(note != null ? note : "Thanh toán dịch vụ Coaching 1-1");

        walletTransactionRepository.save(tx);

        log.info("Đã trừ {} VNĐ từ ví của User ID {} cho giao dịch {}", amount, userId, referenceId);
    }
}