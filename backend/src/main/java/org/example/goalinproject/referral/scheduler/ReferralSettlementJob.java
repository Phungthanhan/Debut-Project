package org.example.goalinproject.referral.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.example.goalinproject.promotion.service.VoucherService; // Dùng để tạo voucher issuance
import org.example.goalinproject.repository.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class ReferralSettlementJob {

    private final ReferralRewardRepository rewardRepo;
    private final ReferralEventRepository eventRepo;
    private final PaymentTransactionRepository transactionRepo;
    private final VoucherRepository voucherRepo;
    private final VoucherIssuanceRepository issuanceRepo;
    private final StudentProfileRepository studentRepo;

    // Chạy lúc 02:00 sáng hàng ngày
    @Scheduled(cron = "0 0 2 * * ?")
    public void processSettlement() {
        log.info("=== BẮT ĐẦU QUÉT THƯỞNG REFERRAL ===");

        // Thời gian "chín muồi": 7 ngày trước (để trừ hao thời gian hoàn tiền)
        LocalDateTime threshold = LocalDateTime.now().minusDays(7);

        List<ReferralReward> pendingRewards = rewardRepo.findPendingRewards(threshold);
        log.info("Tìm thấy {} khoản thưởng cần xử lý.", pendingRewards.size());

        for (ReferralReward reward : pendingRewards) {
            try {
                settleSingleReward(reward);
            } catch (Exception e) {
                log.error("Lỗi xử lý reward ID {}: {}", reward.getId(), e.getMessage());
            }
        }

        log.info("=== KẾT THÚC QUÉT THƯỞNG ===");
    }

    @Transactional
    public void settleSingleReward(ReferralReward reward) {
        if ("CASH".equals(reward.getRewardType())) {
            log.info("Bỏ qua Reward ID {} vì đây là CASH, cần Kế toán duyệt tay.", reward.getId());
            return;
        }

        // 1. Truy ngược về Transaction gốc để check trạng thái
        ReferralEvent event = eventRepo.findById(reward.getReferralEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        PaymentTransaction txn = transactionRepo.findById(event.getPaymentTransactionId())
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        // 2. Nếu đơn hàng bị Hoàn tiền hoặc Lỗi -> HỦY THƯỞNG
        if (txn.getStatus() == TransactionStatus.REFUNDED || txn.getStatus() == TransactionStatus.FAILED) {
            log.warn("Hủy thưởng ID {} do đơn hàng {} trạng thái {}", reward.getId(), txn.getTxnRef(), txn.getStatus());
            // Có thể xóa reward hoặc set status = CANCELLED (nếu entity có field status)
            // Ở đây ta xóa để sạch data hoặc set isSettled=true nhưng value=0 (tùy nghiệp vụ)
            rewardRepo.delete(reward);
            return;
        }

        // 3. THỰC HIỆN TRẢ THƯỞNG (Ở đây demo trả bằng VOUCHER 50K)
        // Tìm Student Profile của người được thưởng
        StudentProfiles beneficiary = studentRepo.findByUserId(reward.getBeneficiaryId())
                .orElse(null);

        if (beneficiary == null) {
            log.warn("Không tìm thấy profile học viên cho user ID {}", reward.getBeneficiaryId());
            return; // Skip
        }

        // Tìm Voucher mẫu để tặng (Ví dụ mã voucher hệ thống: "REWARD_REF_50K")
        // Bạn cần tạo sẵn 1 voucher master trong DB với code này
        Voucher rewardVoucher = voucherRepo.findByCode("REWARD_REF_50K").orElse(null);

        if (rewardVoucher != null) {
            // Cấp voucher
            VoucherIssuance issuance = new VoucherIssuance();
            issuance.setVoucherId(rewardVoucher.getId());
            issuance.setStudentId(beneficiary.getId());
            issuance.setIssuedReason("Thưởng giới thiệu từ đơn hàng " + txn.getTxnRef());
            issuance = issuanceRepo.save(issuance);

            // Link vào reward
            reward.setVoucherIssuanceId(issuance.getId());
        }

        // 4. Đánh dấu đã trả thưởng
        reward.setIsSettled(true);
        reward.setSettledAt(LocalDateTime.now());
        rewardRepo.save(reward);

        log.info("Đã trả thưởng thành công cho Reward ID {}", reward.getId());
    }
}