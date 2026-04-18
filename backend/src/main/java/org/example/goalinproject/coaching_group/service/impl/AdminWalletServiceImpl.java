package org.example.goalinproject.coaching_group.service.impl;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.goalinproject.coaching_group.dto.response.AdminUserWalletViewResponse;
import org.example.goalinproject.coaching_group.dto.response.AdminWithdrawalResponse;
import org.example.goalinproject.coaching_group.dto.response.WalletTransactionResponse;
import org.example.goalinproject.coaching_group.enums.WalletTransactionType;
import org.example.goalinproject.coaching_group.enums.WithdrawalStatus;
import org.example.goalinproject.coaching_group.service.AdminWalletService;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.example.goalinproject.coaching_group.dto.request.ApproveWithdrawalRequest;
import org.springframework.transaction.annotation.Transactional;
import org.example.goalinproject.coaching_group.dto.request.RejectWithdrawalRequest;
import org.apache.poi.ss.usermodel.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminWalletServiceImpl implements AdminWalletService {

    private final WithdrawalRequestRepository withdrawalRequestRepository;
    private final UserWalletRepository userWalletRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final AdminWalletLogRepository adminWalletLogRepository;
    private final HttpServletRequest httpServletRequest;
    private final UserRepository userRepository;


    @Override
    public List<AdminWithdrawalResponse> getWithdrawalRequests(String status) {
        List<WithdrawalRequest> requests = (status != null && !status.isEmpty())
                ? withdrawalRequestRepository.findByStatus(WithdrawalStatus.valueOf(status))
                : withdrawalRequestRepository.findAll();

        return requests.stream().map(req -> {
            // Lấy thông tin User
            UserWallet wallet = userWalletRepository.findById(req.getWalletId()).orElseThrow();
            User user = userRepository.findById(wallet.getUserId()).orElseThrow();

            // 🔥 CHẠY RADAR KIỂM TRA RỦI RO
            List<String> flags = checkFraud(req, wallet.getId());

            return AdminWithdrawalResponse.builder()
                    .withdrawId(req.getId())
                    .userId(user.getId())
                    .fullName(user.getFullName())
                    .amount(req.getAmount())
                    .bankName(req.getBankCode())
                    .accountNumber(req.getAccountNumber())
                    .accountName(req.getAccountName())
                    .status(req.getStatus().toString())
                    .createdAt(req.getCreatedAt())
                    .adminNote(req.getAdminNote())
                    .fraudFlags(flags) // Gắn cờ vào đây
                    .build();
        }).collect(Collectors.toList());
    }

    // 🔥 LOGIC RADAR BẮT GIAN LẬN
    private List<String> checkFraud(WithdrawalRequest req, Long walletId) {
        List<String> flags = new ArrayList<>();

        // RULE 1: Rút quá nhanh (< 5 phút từ lần nạp cuối)
        walletTransactionRepository.findFirstByWalletIdAndTransactionTypeOrderByCreatedAtDesc(walletId, WalletTransactionType.DEPOSIT)
                .ifPresent(tx -> {
                    long minutes = Duration.between(tx.getCreatedAt(), req.getCreatedAt()).toMinutes();
                    if (minutes <= 5 && minutes >= 0) {
                        flags.add("⚡ RÚT SIÊU TỐC: Vừa nạp tiền " + minutes + " phút trước.");
                    }
                });

        // RULE 2: Số dư ảo (Tổng tiền đòi rút > Tổng lịch sử Nạp + Hoàn)
        BigDecimal historicalInflow = walletTransactionRepository.sumHistoricalInflow(walletId,
                Arrays.asList(WalletTransactionType.DEPOSIT, WalletTransactionType.REFUND));
        if (req.getAmount().compareTo(historicalInflow) > 0) {
            flags.add("⚠️ SỐ DƯ BẤT THƯỜNG: Đòi rút " + req.getAmount() + "đ nhưng lịch sử Nạp/Hoàn chỉ có " + historicalInflow + "đ.");
        }

        // RULE 3: Trùng STK (Phát hiện Clone)
        int duplicateCount = withdrawalRequestRepository.countDistinctWalletsByAccountNumber(req.getAccountNumber());
        if (duplicateCount > 1) {
            flags.add("👯 CLONE TÀI KHOẢN: STK này đang được liên kết với " + duplicateCount + " tài khoản học viên khác nhau.");
        }

        return flags;
    }

    @Override
    @Transactional
    public Boolean approveWithdrawal(Long withdrawId, ApproveWithdrawalRequest request, User admin) {
        WithdrawalRequest withdrawReq = withdrawalRequestRepository.findById(withdrawId)
                .orElseThrow(() -> new RuntimeException("Yêu cầu không tồn tại"));

        if (withdrawReq.getStatus() != WithdrawalStatus.PENDING) {
            throw new RuntimeException("Yêu cầu này không ở trạng thái chờ nhân viên xử lý");
        }

        BigDecimal THRESHOLD_MANAGER = new BigDecimal("5000000"); // 5 Triệu

        if (withdrawReq.getAmount().compareTo(THRESHOLD_MANAGER) >= 0) {
            if (request.getTxCode() == null || request.getTxCode().trim().isEmpty()) {
                throw new RuntimeException("Thao tác thất bại: Bắt buộc phải nhập ghi chú khi đề xuất lên Sếp!");
            }

            withdrawReq.setStatus(WithdrawalStatus.PENDING_MANAGER);
            withdrawReq.setAdminNote("NV Đề xuất: " + request.getTxCode());
            withdrawalRequestRepository.save(withdrawReq);

            this.saveLog(admin, withdrawReq, "PROPOSE_APPROVAL",
                    "Đã kiểm tra đối soát, đề xuất Quản lý duyệt chi. Ghi chú NV: " + request.getTxCode());
        } else {
            // ✅ Lệnh nhỏ: Nhân viên tự duyệt
            if (request.getTxCode() == null || request.getTxCode().trim().isEmpty()) {
                throw new RuntimeException("Thao tác thất bại: Bắt buộc cung cấp Mã giao dịch (Trace ID) ngân hàng để làm chứng từ đối soát!");
            }

            // 🔥 BẮT BUỘC CÓ ẢNH BIÊN LAI (UNC)
            if (request.getReceiptUrl() == null || request.getReceiptUrl().trim().isEmpty()) {
                throw new RuntimeException("Thao tác thất bại: Bắt buộc đính kèm ảnh Ủy nhiệm chi / Chuyển khoản!");
            }

            withdrawReq.setStatus(WithdrawalStatus.APPROVED);
            withdrawReq.setTransactionCode(request.getTxCode());
            withdrawReq.setReceiptUrl(request.getReceiptUrl()); // 🔥 LƯU VÀO DB
            withdrawReq.setAdminNote("Đã chuyển khoản (Mã GD: " + request.getTxCode() + ")");
            withdrawalRequestRepository.save(withdrawReq);

            WalletTransaction tx = new WalletTransaction();
            tx.setWalletId(withdrawReq.getWalletId());
            tx.setAmount(withdrawReq.getAmount().negate());
            tx.setTransactionType(WalletTransactionType.WITHDRAWAL);
            tx.setReferenceId(withdrawReq.getId());
            tx.setNote("Rút tiền thành công về ngân hàng (Mã GD: " + request.getTxCode() + ")");
            walletTransactionRepository.save(tx);

            this.saveLog(admin, withdrawReq, "APPROVE_WITHDRAWAL",
                    "Duyệt chuyển khoản lệnh nhỏ. Mã GD: " + request.getTxCode());
        }
        return true;
    }

    @Override
    @Transactional
    public Boolean approveByManager(Long withdrawId, ApproveWithdrawalRequest request, User manager) {
        WithdrawalRequest withdrawReq = withdrawalRequestRepository.findById(withdrawId)
                .orElseThrow(() -> new RuntimeException("Yêu cầu không tồn tại"));

        if (withdrawReq.getStatus() != WithdrawalStatus.PENDING_MANAGER) {
            throw new RuntimeException("Yêu cầu chưa được nhân viên đề xuất hoặc đã xử lý xong");
        }

        if (request.getTxCode() == null || request.getTxCode().trim().isEmpty()) {
            throw new RuntimeException("Thao tác thất bại: Quản lý vui lòng nhập Mã giao dịch (Trace ID) để hoàn tất đối soát!");
        }

        // 🔥 BẮT BUỘC CÓ ẢNH BIÊN LAI (UNC)
        if (request.getReceiptUrl() == null || request.getReceiptUrl().trim().isEmpty()) {
            throw new RuntimeException("Thao tác thất bại: Bắt buộc đính kèm ảnh Ủy nhiệm chi / Chuyển khoản!");
        }

        withdrawReq.setStatus(WithdrawalStatus.APPROVED);
        withdrawReq.setTransactionCode(request.getTxCode());
        withdrawReq.setReceiptUrl(request.getReceiptUrl()); // 🔥 LƯU VÀO DB
        withdrawReq.setAdminNote("Sếp đã duyệt (Mã GD: " + request.getTxCode() + ")");
        withdrawalRequestRepository.save(withdrawReq);

        WalletTransaction tx = new WalletTransaction();
        tx.setWalletId(withdrawReq.getWalletId());
        tx.setAmount(withdrawReq.getAmount().negate());
        tx.setTransactionType(WalletTransactionType.WITHDRAWAL);
        tx.setReferenceId(withdrawReq.getId());
        tx.setNote("Rút tiền thành công về ngân hàng (Mã GD: " + request.getTxCode() + ")");
        walletTransactionRepository.save(tx);

        this.saveLog(manager, withdrawReq, "MANAGER_APPROVE",
                "Quản lý cấp cao đã phê duyệt xuất quỹ. Mã GD: " + request.getTxCode());

        return true;
    }

    @Override
    @Transactional
    public Boolean rejectWithdrawal(Long withdrawId, RejectWithdrawalRequest request, User currentAdmin) {
        log.info("Admin is REJECTING withdrawal request ID: {}", withdrawId);

        WithdrawalRequest withdrawal = withdrawalRequestRepository.findById(withdrawId)
                .orElseThrow(() -> new RuntimeException("Yêu cầu rút tiền không tồn tại"));

        if (withdrawal.getStatus() != WithdrawalStatus.PENDING && withdrawal.getStatus() != WithdrawalStatus.PENDING_MANAGER) {
            throw new RuntimeException("Không thể từ chối yêu cầu ở trạng thái này");
        }
        if (request.getReason() == null || request.getReason().trim().isEmpty()) {
            throw new RuntimeException("Thao tác thất bại: Bắt buộc phải nhập lý do từ chối để thông báo lại cho học viên!");
        }

        withdrawal.setStatus(WithdrawalStatus.REJECTED);
        withdrawal.setAdminNote("Từ chối: " + request.getReason());
        withdrawalRequestRepository.save(withdrawal);

        UserWallet wallet = userWalletRepository.findWithLockingById(withdrawal.getWalletId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ví của người dùng"));

        wallet.setAvailableCredit(wallet.getAvailableCredit().add(withdrawal.getAmount()));
        userWalletRepository.save(wallet);

        log.info("Successfully rejected withdrawal ID: {} and refunded {} to wallet.", withdrawId, withdrawal.getAmount());
        saveLog(currentAdmin, withdrawal, "REJECT",
                "Từ chối rút tiền. Lý do: " + request.getReason());

        return true;
    }

    @Override
    public AdminUserWalletViewResponse getUserWalletView(Long userId) {
        // 1. Lấy ví của user
        UserWallet wallet = userWalletRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Người dùng chưa có ví"));

        // 2. Lấy lịch sử giao dịch
        List<WalletTransaction> transactions = walletTransactionRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId());

        // 3. Map sang DTO
        List<WalletTransactionResponse> txList = transactions.stream().map(tx -> WalletTransactionResponse.builder()
                .id(tx.getId())
                .type(tx.getTransactionType().toString())
                .amount(tx.getAmount())
                .date(tx.getCreatedAt())
                .note(tx.getNote())
                .build()
        ).collect(Collectors.toList());

        return AdminUserWalletViewResponse.builder()
                .currentBalance(wallet.getAvailableCredit())
                .transactions(txList)
                .build();
    }

    @Override
    public ByteArrayInputStream exportWithdrawalsToExcel(LocalDateTime start, LocalDateTime end) {
        List<WithdrawalRequest> requests = withdrawalRequestRepository.findByDateRange(start, end);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Withdrawals Report");

            // 1. Tạo Header
            Row headerRow = sheet.createRow(0);
            String[] columns = {"ID", "Người rút", "Số tiền", "Ngân hàng", "STK", "Chủ TK", "Trạng thái", "Ngày tạo", "Mã giao dịch"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                // (Tùy chọn) Bác có thể thêm style in đậm cho header ở đây
            }

            // 2. Đổ dữ liệu
            int rowIdx = 1;
            for (WithdrawalRequest req : requests) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(req.getId());
                row.createCell(1).setCellValue(req.getAccountName()); // Hoặc tên user từ bảng User
                row.createCell(2).setCellValue(req.getAmount().doubleValue());
                row.createCell(3).setCellValue(req.getBankCode());
                row.createCell(4).setCellValue(req.getAccountNumber());
                row.createCell(5).setCellValue(req.getAccountName());
                row.createCell(6).setCellValue(req.getStatus().toString());
                row.createCell(7).setCellValue(req.getCreatedAt().toString());
                row.createCell(8).setCellValue(req.getTransactionCode() != null ? req.getTransactionCode() : "");
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi xuất file Excel: " + e.getMessage());
        }
    }

    // Sửa lại Helper Method ghi log
    private void saveLog(User admin, WithdrawalRequest withdrawReq, String action, String note) {
        String ip = httpServletRequest.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) ip = httpServletRequest.getRemoteAddr();

        // Lấy tên học viên (Giả sử bác có hàm này, hoặc lấy từ bảng User)
        String studentName = withdrawReq.getAccountName(); // Hoặc query từ User Repo

        AdminWalletLog logEntry = AdminWalletLog.builder()
                .adminId(admin.getId())
                .adminName(admin.getFullName())
                .action(action)
                .withdrawalRequestId(withdrawReq.getId())
                .amount(withdrawReq.getAmount())
                .targetUserName(studentName) // 🔥 Ghi vào log
                .targetBankInfo(withdrawReq.getBankCode() + " - " + withdrawReq.getAccountNumber()) // 🔥 Ghi vào log
                .note(note)
                .ipAddress(ip)
                .createdAt(LocalDateTime.now())
                .build();

        adminWalletLogRepository.save(logEntry);
    }

    @Override
    public List<AdminWalletLog> getAllWalletLogs() {
        return adminWalletLogRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public Page<AdminWalletLog> getWalletLogs(String keyword, String action, Pageable pageable) {
        // Fix lỗi param rỗng từ FE gửi lên
        String safeAction = (action != null && !action.trim().isEmpty()) ? action : null;
        String safeKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword : null;

        return adminWalletLogRepository.searchLogs(safeKeyword, safeAction, pageable);
    }

}