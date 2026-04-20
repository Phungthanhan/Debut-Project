package org.example.goalinproject.promotion.service;

import org.example.goalinproject.entity.Voucher;
import org.example.goalinproject.entity.VoucherIssuance;
import org.example.goalinproject.promotion.dto.request.ManualIssuanceRequest;
import org.example.goalinproject.promotion.dto.response.VoucherResponse;
import org.example.goalinproject.promotion.dto.response.VoucherStatsResponse;
import org.example.goalinproject.promotion.dto.response.VoucherUsageResponse;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.springframework.data.domain.Page;

import java.util.List;

public interface VoucherService {
    // Admin CRUD
    Voucher createVoucher(Voucher voucher);
    Voucher updateVoucher(Long id, Voucher voucherDetails);
    Voucher getVoucherDetail(Long id);
    Page<Voucher> getVouchers(String keyword, VoucherStatus status, int page, int limit);

    // Admin Actions
    void changeStatus(Long id, VoucherStatus status);
    void deleteVoucher(Long id); // Soft delete
    Page<VoucherUsageResponse> getVoucherUsages(Long voucherId, int page, int limit);
    VoucherStatsResponse getVoucherStats(Long voucherId);
    void manualIssueVoucher(ManualIssuanceRequest req);

}