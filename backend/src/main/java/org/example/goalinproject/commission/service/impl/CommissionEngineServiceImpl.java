package org.example.goalinproject.commission.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.commission.service.CommissionEngineService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommissionEngineServiceImpl implements CommissionEngineService {

    private final CommissionTransactionRepository commissionTransactionRepo;
    private final AffiliateProfileRepository affiliateProfileRepo;
    private final CommissionPolicyRepository policyRepo;
    private final CommissionPolicyTierRepository tierRepo;

    @Override
    @Transactional
    public void calculateAndDistributeCommission(Long paymentTxnId, Long directReferrerId, BigDecimal orderAmount) {
        // 1. Lấy chính sách Hoa hồng đang được áp dụng (Active)
        CommissionPolicy activePolicy = policyRepo.findFirstByIsActiveTrue()
                .orElseThrow(() -> new RuntimeException("Chưa có chính sách hoa hồng nào đang được kích hoạt!"));

        // 2. Lấy cấu hình các Tầng (% của F1, F2...)
        List<CommissionPolicyTier> tiers = tierRepo.findByPolicyIdOrderByLevelDepthAsc(activePolicy.getId());
        if (tiers.isEmpty()) {
            log.warn("Chính sách {} chưa được cấu hình % cho các tầng. Bỏ qua chia hoa hồng.", activePolicy.getName());
            return;
        }

        // 3. QUÉT CÂY ĐA TẦNG (Tree Traversal)
        Long currentAffiliateId = directReferrerId;
        int currentLevel = 1; // Bắt đầu từ F1

        while (currentAffiliateId != null && currentLevel <= tiers.size()) {

            // Tìm % hoa hồng tương ứng với Tầng hiện tại
            int finalCurrentLevel = currentLevel;
            CommissionPolicyTier currentTier = tiers.stream()
                    .filter(t -> t.getLevelDepth() == finalCurrentLevel)
                    .findFirst()
                    .orElse(null);

            if (currentTier != null && currentTier.getCommissionPercent() != null) {
                // Tính toán số tiền được nhận: (Giá trị đơn hàng * % Tầng) / 100
                BigDecimal commissionPercent = currentTier.getCommissionPercent();
                BigDecimal commissionAmount = orderAmount.multiply(commissionPercent)
                        .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);

                // 4. LƯU VÀO SỔ CÁI (TRẠNG THÁI PENDING)
                CommissionTransaction commissionTx = new CommissionTransaction();
                commissionTx.setOrderId(paymentTxnId);
                commissionTx.setBeneficiaryUserId(currentAffiliateId);
                commissionTx.setLevelFromBuyer(currentLevel); // Lưu lại F mấy
                commissionTx.setGrossAmount(commissionAmount);
                commissionTx.setTaxDeductedAmount(BigDecimal.ZERO); // Thuế tính sau nếu cần
                commissionTx.setNetAmount(commissionAmount);
                commissionTx.setStatus("PENDING"); // 🚨 QUAN TRỌNG: Nằm chờ Kế toán duyệt
                commissionTx.setCreatedAt(LocalDateTime.now());

                commissionTransactionRepo.save(commissionTx);
                log.info("Đã tạo hoa hồng PENDING {} VNĐ cho CTV {} (F{}) từ đơn hàng {}",
                        commissionAmount, currentAffiliateId, currentLevel, paymentTxnId);
            }

            // 5. Tìm Tuyến trên (Người đã giới thiệu ra CTV hiện tại) để chạy tiếp vòng lặp cho F2, F3...
            AffiliateProfile currentProfile = affiliateProfileRepo.findById(currentAffiliateId).orElse(null);
            if (currentProfile != null && currentProfile.getParentId() != null) {
                currentAffiliateId = currentProfile.getParentId(); // Nhảy lên người cha
                currentLevel++; // Tăng cấp độ lên (Từ F1 lên F2)
            } else {
                // Nếu CTV này không ai giới thiệu (Gốc rễ), thoát vòng lặp.
                break;
            }
        }
    }

    // =========================================================================
    // HÀM XỬ LÝ KHI KHÁCH HÀNG HOÀN TIỀN / HỦY GÓI (CHỐNG GIAN LẬN)
    // =========================================================================
    @Override
    @Transactional
    public void revokeCommissionOnRefund(Long paymentTxnId) {
        // Tìm tất cả các khoản hoa hồng liên quan đến đơn hàng này
        List<CommissionTransaction> transactions = commissionTransactionRepo.findByOrderId(paymentTxnId);

        for (CommissionTransaction tx : transactions) {
            // Chỉ hủy các khoản chưa được Kế toán duyệt trả tiền
            if ("PENDING".equals(tx.getStatus())) {
                tx.setStatus("CANCELED");
                tx.setNote("Đơn hàng đã bị hoàn tiền. Hoa hồng bị hủy bỏ.");
                commissionTransactionRepo.save(tx);
                log.info("Đã HỦY hoa hồng của CTV {} do đơn hàng {} bị hoàn tiền.", tx.getBeneficiaryUserId(), paymentTxnId);
            }
            else if ("SETTLED".equals(tx.getStatus())) {
                // 🚨 CẢNH BÁO MẠNH: Nếu Kế toán đã lỡ chuyển tiền cho CTV rồi mà khách lại đòi Refund
                // Thường hệ thống sẽ tạo ra 1 khoản HOA HỒNG ÂM để trừ vào tháng sau
                log.error("CẢNH BÁO: Đơn hàng {} bị hoàn tiền nhưng hoa hồng đã được thanh toán cho CTV {}!", paymentTxnId, tx.getBeneficiaryUserId());
                // Tương lai bạn có thể code thêm đoạn tạo RefundTransaction ở đây
            }
        }
    }
}
