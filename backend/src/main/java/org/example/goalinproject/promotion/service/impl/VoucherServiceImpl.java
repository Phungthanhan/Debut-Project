package org.example.goalinproject.promotion.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.entity.StudentProfiles;
import org.example.goalinproject.entity.Voucher;
import org.example.goalinproject.entity.VoucherIssuance;
import org.example.goalinproject.promotion.dto.request.ManualIssuanceRequest;
import org.example.goalinproject.promotion.dto.response.VoucherResponse;
import org.example.goalinproject.promotion.dto.response.VoucherStatsResponse;
import org.example.goalinproject.promotion.enums.DiscountType;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.example.goalinproject.promotion.service.VoucherService;
import org.example.goalinproject.repository.StudentProfileRepository;
import org.example.goalinproject.repository.VoucherIssuanceRepository;
import org.example.goalinproject.repository.VoucherRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VoucherServiceImpl implements VoucherService {

    private final VoucherRepository voucherRepo;
    private final VoucherIssuanceRepository issuanceRepo;
    private final StudentProfileRepository studentRepo;

    @Override
    @Transactional
    public Voucher createVoucher(Voucher req) {
        if (voucherRepo.findByCode(req.getCode()).isPresent()) {
            throw new RuntimeException("Mã voucher '" + req.getCode() + "' đã tồn tại!");
        }
        if (req.getValidTo() != null && req.getValidFrom() != null && req.getValidTo().isBefore(req.getValidFrom())) {
            throw new RuntimeException("Ngày kết thúc phải sau ngày bắt đầu.");
        }

        // Default values
        if (req.getStatus() == null) req.setStatus(VoucherStatus.DRAFT);
        if (req.getUsedCount() == null) req.setUsedCount(0);
        if (req.getIsVisible() == null) req.setIsVisible(true);

        return voucherRepo.save(req);
    }

    @Override
    @Transactional
    public Voucher updateVoucher(Long id, Voucher details) {
        Voucher existing = getVoucherDetail(id);

        try {
            // 🔥 BUSINESS RULE: Nếu voucher đã có người dùng, hạn chế sửa các trường nhạy cảm
            if (existing.getUsedCount() > 0) {
                // Chỉ cho sửa: Hạn sử dụng, Limit, Điều kiện mở rộng, Trạng thái, Ẩn/Hiện
                existing.setValidTo(details.getValidTo());
                existing.setUsageLimit(details.getUsageLimit());
                existing.setConditions(details.getConditions()); // JSONB
                existing.setIsVisible(details.getIsVisible());
                existing.setStatus(details.getStatus());

                // Nếu cố tình sửa giá trị tiền -> Báo lỗi hoặc Log warning (Ở đây chọn cách lờ đi, giữ nguyên giá trị cũ)
            } else {
                // Chưa ai dùng -> Update Full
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
            // 🔥 CONCURRENCY CONTROL: Bắt lỗi version lệch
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
        // 🔥 FIX: Nếu keyword null thì gán bằng rỗng ""
        String searchKey = (keyword == null) ? "" : keyword;

        return voucherRepo.searchVouchers(searchKey, status,
                PageRequest.of(page - 1, limit, Sort.by("createdAt").descending()));
    }

    @Override
    @Transactional
    public void changeStatus(Long id, VoucherStatus status) {
        Voucher v = getVoucherDetail(id);
        v.setStatus(status);
        voucherRepo.save(v);
    }

    @Override
    @Transactional
    public void deleteVoucher(Long id) {
        Voucher v = getVoucherDetail(id);
        // Soft Delete: Chuyển sang DISABLED hoặc EXPIRED
        v.setStatus(VoucherStatus.DISABLED);
        voucherRepo.save(v);
    }
    // --- API-187: Lịch sử sử dụng ---
    @Override
    public Page<VoucherIssuance> getVoucherUsages(Long voucherId, int page, int limit) {
        return issuanceRepo.findByVoucherId(voucherId,
                PageRequest.of(page - 1, limit, Sort.by("usedAt").descending()));
    }

    // --- API-188: Thống kê nhanh ---
    @Override
    public VoucherStatsResponse getVoucherStats(Long voucherId) {
        Voucher v = getVoucherDetail(voucherId);

        // 1. Tổng số lần dùng (Query thực tế từ bảng history cho chuẩn xác)
        long realUsedCount = issuanceRepo.countByVoucherId(voucherId);

        // 2. Tính tổng tiền đã giảm (Hơi nặng nếu data lớn, có thể cache sau)
        // Cách đơn giản: Loop qua page hoặc dùng @Query SUM trong Repo
        // Ở đây giả định lấy từ field usedCount của Voucher cho nhanh (nếu logic sync chuẩn)

        return VoucherStatsResponse.builder()
                .totalUsed(realUsedCount)
                .remainingUsage(v.getUsageLimit() == null ? null : v.getUsageLimit() - (int)realUsedCount)
                .totalDiscountAmount(BigDecimal.ZERO) // TODO: Viết thêm Query SUM amount trong Repo
                .build();
    }

    // --- API-190: Cấp voucher thủ công (CSKH) ---
    @Override
    @Transactional
    public void manualIssueVoucher(ManualIssuanceRequest req) {
        // 1. Validate
        Voucher v = getVoucherDetail(req.getVoucherId());
        StudentProfiles student = studentRepo.findById(req.getStudentId())
                .orElseThrow(() -> new RuntimeException("Học viên không tồn tại"));

        if (issuanceRepo.existsByVoucherIdAndStudentId(v.getId(), student.getId())) {
            throw new RuntimeException("Học viên này đã được cấp voucher này rồi.");
        }

        // 2. Tạo bản ghi Issuance (Đánh dấu là đã cấp nhưng chưa dùng, hoặc dùng ngay tùy logic)
        // Thông thường "Manual Issue" nghĩa là gán voucher vào ví user.
        VoucherIssuance issuance = new VoucherIssuance();
        issuance.setVoucher(v);
        issuance.setStudent(student);
        issuance.setIssuedReason(req.getReason());
        issuance.setUsedAt(null); // Chưa dùng, chỉ mới cấp

        issuanceRepo.save(issuance);
    }
}