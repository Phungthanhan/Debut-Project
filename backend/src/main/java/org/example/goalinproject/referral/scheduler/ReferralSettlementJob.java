// backend/src/main/java/org/example/goalinproject/referral/scheduler/ReferralSettlementJob.java
package org.example.goalinproject.referral.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.class_service_management.enums.ECoachingStatus;
import org.example.goalinproject.coaching_group.enums.BookingStatus;
import org.example.goalinproject.enrollment.enums.TransactionType;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.enrollment.enums.ClassStatus;
import org.example.goalinproject.coaching_group.enums.JourneyStatus;
import org.example.goalinproject.promotion.enums.TransactionStatus;
import org.example.goalinproject.referral.service.ReferralService;
import org.example.goalinproject.repository.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class ReferralSettlementJob {

    private final PaymentTransactionRepository transactionRepo;
    private final ClassRepository classRepo;
    private final StudentJourneyRepository journeyRepo;

    // Dùng lại đúng trái tim logic ta đã xây dựng
    private final ReferralService referralService;
    private final CoachingRepository coachingRepository;
    private final ClassBookingRepository classBookingRepository;

//  @Scheduled(cron = "0 * * * * ?") // sửa để test(Tôn)
    @Scheduled(cron = "0 0 2 * * ?")
    public void processSettlement() {
        log.info("=== BẮT ĐẦU QUÉT ĐỐI SOÁT REFERRAL ===");

        List<PaymentTransaction> pendingTransactions = transactionRepo.findTransactionsWithPendingRewards();

        for (PaymentTransaction txn : pendingTransactions) {
            try {
                // 1. Nếu đơn hàng gốc đã bị Refund/Failed -> Hủy thưởng ngay
                if (txn.getStatus() == TransactionStatus.REFUNDED || txn.getStatus() == TransactionStatus.FAILED) {
                    referralService.cancelReferralReward(txn.getId());
                    continue;
                }

                // 2. XỬ LÝ THEO LOẠI HÌNH HỌC TẬP

                // KỊCH BẢN: COACHING GROUP (Cọc 30%)
                if (txn.getTransactionType() == TransactionType.COACHING_PACKAGE && txn.getStudentId() != null) {

                    // Kiểm tra xem học viên này đã đóng đủ 100% tiền chưa?
                    // (Giả sử ta dựa vào field isFullyPaid trong ClassBooking mà bạn vừa thêm)
                    ClassBooking booking = classBookingRepository.findFirstByStudentIdAndPathwayIdOrderByCreatedAtDesc(
                            txn.getStudentId(), txn.getPackageId()
                    ).orElse(null);

                    if (booking != null) {
                        // TRƯỜNG HỢP 1: Đã đóng đủ 100% và Lớp đã COMPLETED
                        if (Boolean.TRUE.equals(booking.getIsFullyPaid())) {
                            StudentJourney journey = journeyRepo.findByStudentIdAndPathwayId(txn.getStudentId(), txn.getPackageId()).orElse(null);
                            if (journey != null && journey.getStatus() == JourneyStatus.COMPLETED) {
                                log.info("Giao dịch {} đủ điều kiện: Đã đóng đủ & Học xong.", txn.getId());
                                referralService.settleReferralReward(txn.getId());
                            }
                        }
                        // TRƯỜNG HỢP 2: DỌN DẸP - Nếu quá 30 ngày kể từ khi cọc mà vẫn chưa đóng 70%
                        // Hoặc Booking đã bị CANCELLED do bỏ cọc
                        else if (booking.getStatus() == BookingStatus.CANCELLED ||
                                booking.getCreatedAt().isBefore(LocalDateTime.now().minusDays(30))) {
                            log.warn("Hủy hoa hồng giao dịch {} do học viên bỏ cọc hoặc quá hạn đóng 70%.", txn.getId());
                            referralService.cancelReferralReward(txn.getId());
                        }
                    }
                }

                // KỊCH BẢN: LỚP PUBLIC (Trả thẳng 100%)
                else if (txn.getClassId() != null) {
                    ClassEntity clazz = classRepo.findById(txn.getClassId()).orElse(null);
                    if (clazz != null && clazz.getStatus() == ClassStatus.COMPLETED) {
                        referralService.settleReferralReward(txn.getId());
                    }
                }

                // KỊCH BẢN: COACHING 1-1
                else if (txn.getCoachingSessionId() != null) {
                    CoachingSession session = coachingRepository.findById(txn.getCoachingSessionId()).orElse(null);
                    if (session != null && session.getStatus() == ECoachingStatus.COMPLETED) {
                        referralService.settleReferralReward(txn.getId());
                    }
                }

                else if (txn.getDiscTestAttemptId() != null) {
                    // Vì DISC test là sản phẩm số, thanh toán xong là học viên nhận được kết quả (ResultLevel.FULL)
                    // Nên không cần điều kiện chờ COMPLETED như lớp học, có thể Settle trả thưởng luôn!
                    log.info("Thực hiện đối soát hoa hồng cho bài test DISC, Transaction ID: {}", txn.getId());
                    referralService.settleReferralReward(txn.getId());
                }

            } catch (Exception e) {
                log.error("Lỗi đối soát Transaction ID {}: {}", txn.getId(), e.getMessage());
            }
        }
        log.info("=== KẾT THÚC ĐỐI SOÁT ===");
    }
}