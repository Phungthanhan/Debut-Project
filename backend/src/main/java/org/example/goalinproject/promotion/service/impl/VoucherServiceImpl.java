// backend/src/main/java/org/example/goalinproject/promotion/service/impl/VoucherServiceImpl.java
package org.example.goalinproject.promotion.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.exception.ErrorCode;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.promotion.dto.request.ManualIssuanceRequest;
import org.example.goalinproject.promotion.dto.response.VoucherStatsResponse;
import org.example.goalinproject.promotion.dto.response.VoucherUsageResponse;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.example.goalinproject.promotion.service.VoucherService;
import org.example.goalinproject.repository.*;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VoucherServiceImpl implements VoucherService {

    private final VoucherRepository voucherRepo;
    private final VoucherIssuanceRepository issuanceRepo;
    private final StudentProfileRepository studentRepo;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final UserRepository userRepository;

    // 🔥 HÀM BẢO VỆ LÕI: Chặn mọi bẫy tiền tệ và thời gian
    private void validateVoucherRules(Voucher req, boolean isUpdate) {
        LocalDateTime now = LocalDateTime.now();

        // 1. Bảo vệ Thời gian
        if (req.getValidTo() != null) {
            if (!isUpdate && req.getValidTo().isBefore(now)) {
                throw new RuntimeException("Lỗi: Ngày kết thúc không được nằm trong quá khứ!");
            }
            if (req.getValidFrom() != null && req.getValidTo().isBefore(req.getValidFrom())) {
                throw new RuntimeException("Lỗi: Ngày kết thúc phải sau ngày bắt đầu!");
            }
        }

        // 2. Bảo vệ Tiền tệ & Toán học
        if (req.getDiscountValue() == null || req.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Lỗi: Giá trị giảm giá phải lớn hơn 0!");
        }

        // Nếu là giảm theo phần trăm (PERCENT)
        if ("PERCENT".equalsIgnoreCase(req.getDiscountType().name())) {
            if (req.getDiscountValue().compareTo(new BigDecimal("100")) > 0) {
                throw new RuntimeException("Lỗi: Giảm giá phần trăm không được vượt quá 100%!");
            }
            if (req.getMaxDiscountAmount() == null || req.getMaxDiscountAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("Lỗi: Giảm theo % BẮT BUỘC phải thiết lập 'Số tiền giảm tối đa' để tránh thất thoát!");
            }
        }

        // 3. Bảo vệ Giới hạn
        if (req.getUsageLimit() != null && req.getUsageLimit() <= 0) {
            throw new RuntimeException("Lỗi: Giới hạn sử dụng phải lớn hơn 0!");
        }
        
        if (req.getMinOrderAmount() != null && req.getMinOrderAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Lỗi: Giá trị đơn hàng tối thiểu không được là số âm!");
        }
    }

    @Override
    @Transactional
    public Voucher createVoucher(Voucher req) {
        if (voucherRepo.findByCode(req.getCode()).isPresent()) {
            throw new RuntimeException("Mã voucher '" + req.getCode() + "' đã tồn tại!");
        }

        // Kiểm tra logic nghiêm ngặt trước khi tạo
        validateVoucherRules(req, false);

        if (req.getStatus() == null) req.setStatus(VoucherStatus.DRAFT);
        if (req.getUsedCount() == null) req.setUsedCount(0);
        if (req.getIsVisible() == null) req.setIsVisible(true);

        return voucherRepo.save(req);
    }

    @Override
    @Transactional
    public Voucher updateVoucher(Long id, Voucher details) {
        Voucher existing = getVoucherDetail(id);

        // Kiểm tra logic nghiêm ngặt trước khi cập nhật
        validateVoucherRules(details, true);

        try {
            if (existing.getUsedCount() > 0) {
                // Nếu đã có người dùng, KHÔNG CHO ĐỔI: Mã code, loại giảm giá, giá trị giảm
                existing.setValidTo(details.getValidTo());
                existing.setUsageLimit(details.getUsageLimit());
                existing.setConditions(details.getConditions());
                existing.setIsVisible(details.getIsVisible());
                existing.setStatus(details.getStatus());
            } else {
                // Nếu chưa ai dùng, cho phép sửa tất cả
                existing.setCode(details.getCode());
                existing.setDiscountType(details.getDiscountType());
                existing.setDiscountValue(details.getDiscountValue());
                existing.setMinOrderAmount(details.getMinOrderAmount());
                existing.setMaxDiscountAmount(details.getMaxDiscountAmount());
                existing.setValidFrom(details.getValidFrom());
                existing.setValidTo(details.getValidTo());
                existing.setUsageLimit(details.getUsageLimit());
                existing.setConditions(details.getConditions());
                existing.setIsVisible(details.getIsVisible());
                existing.setStatus(details.getStatus());
            }

            return voucherRepo.save(existing);

        } catch (OptimisticLockingFailureException e) {
            throw new RuntimeException("Dữ liệu voucher đã bị thay đổi bởi Admin khác trong khi bạn đang thao tác. Vui lòng tải lại trang!");
        }
    }

    @Override
    public Voucher getVoucherDetail(Long id) {
        return voucherRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Voucher không tồn tại (ID: " + id + ")"));
    }

    @Override
    public Page<Voucher> getVouchers(String keyword, VoucherStatus status, int page, int limit) {
        String searchKey = (keyword == null) ? "" : keyword;
        return voucherRepo.searchVouchers(searchKey, status,
                PageRequest.of(page - 1, limit, Sort.by("createdAt").descending()));
    }

    @Override
    @Transactional
    public void changeStatus(Long id, VoucherStatus status) {
        Voucher v = getVoucherDetail(id);
        
        // Không cho phép Admin tự ý đổi status thành ACTIVE nếu hạn đã qua
        if (status == VoucherStatus.ACTIVE && v.getValidTo() != null && v.getValidTo().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Không thể kích hoạt Voucher đã quá hạn!");
        }
        
        v.setStatus(status);
        voucherRepo.save(v);
    }

    @Override
    @Transactional
    public void deleteVoucher(Long id) {
        Voucher v = getVoucherDetail(id);
        v.setStatus(VoucherStatus.DISABLED);
        voucherRepo.save(v);
    }

    // --- API-187: Lịch sử sử dụng ---
    @Override
    public Page<VoucherUsageResponse> getVoucherUsages(Long voucherId, int page, int limit) {
        // 1. Query thẳng vào bảng Giao dịch (Thay vì bảng Cấp phát)
        Page<PaymentTransaction> transactions = paymentTransactionRepository.findUsagesByVoucherId(
                voucherId,
                PageRequest.of(page - 1, limit, Sort.by("createdAt").descending())
        );

        // 2. Map sang DTO cho Frontend
        return transactions.map(txn -> {
            User user = userRepository.findById(txn.getUserId()).orElse(null);
            String studentName = (user != null && user.getFullName() != null) ? user.getFullName() : "Học viên ẩn danh";

            // Lấy tên lớp học hoặc gói lộ trình
            String itemName = "Đơn hàng #" + txn.getId();
            if (txn.getClassId() != null) itemName = "Lớp Public ID: " + txn.getClassId();
            else if (txn.getPackageId() != null) itemName = "Gói Lộ Trình ID: " + txn.getPackageId();

            return VoucherUsageResponse.builder()
                    .id(txn.getId())
                    .studentName(studentName)
                    .issuedReason(itemName) // Đẩy tên lớp vào đây để Frontend Vue render
                    .usedAt(txn.getCreatedAt())
                    .orderAmount(txn.getAmount())
                    .build();
        });
    }

    // --- API-188: Thống kê nhanh ---
    @Override
    public VoucherStatsResponse getVoucherStats(Long voucherId) {
        Voucher v = getVoucherDetail(voucherId);
        long realUsedCount = issuanceRepo.countByVoucherId(voucherId);

        return VoucherStatsResponse.builder()
                .totalUsed(realUsedCount)
                .remainingUsage(v.getUsageLimit() == null ? null : v.getUsageLimit() - (int)realUsedCount)
                .totalDiscountAmount(BigDecimal.ZERO)
                .build();
    }

    // --- API-190: Cấp voucher thủ công (CSKH) ---
    @Override
    @Transactional
    public void manualIssueVoucher(ManualIssuanceRequest req) {
        Voucher v = getVoucherDetail(req.getVoucherId());
        
        // Kiểm tra xem Voucher có đang chạy không mới được cấp
        if (v.getStatus() != VoucherStatus.ACTIVE) {
            throw new RuntimeException("Chỉ có thể cấp Voucher đang ở trạng thái ACTIVE!");
        }

        StudentProfiles student = studentRepo.findById(req.getStudentId())
                .orElseThrow(() -> new RuntimeException("Học viên không tồn tại"));

        if (issuanceRepo.existsByVoucherIdAndStudentId(v.getId(), student.getId())) {
            throw new RuntimeException("Học viên này đã được cấp voucher này rồi.");
        }

        VoucherIssuance issuance = new VoucherIssuance();
        issuance.setVoucherId(v.getId());
        issuance.setStudentId(student.getId());
        issuance.setIssuedReason(req.getReason());
        issuance.setUsedAt(null);

        issuanceRepo.save(issuance);
    }
}