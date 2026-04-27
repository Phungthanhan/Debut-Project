package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.disc.enums.VerificationChannel;
import org.example.goalinproject.entity.*;
import org.example.goalinproject.repository.*;
import org.example.goalinproject.customer_relationship_management.dto.request.AffiliateVerifyAddRequest;
import org.example.goalinproject.customer_relationship_management.service.CrmAffiliateLeadService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class CrmAffiliateLeadServiceImpl implements CrmAffiliateLeadService {

    private final UserRepository userRepository;
    private final VerificationCodeRepository verificationCodeRepository;
    private final CrmLeadRepository crmLeadRepository;
    private final CrmStageRepository crmStageRepository;
    private final SystemConfigRepository systemConfigRepository;

    @Override
    @Transactional
    public void requestOtpForStudent(String studentIdentifier) {
        // 1. Kiểm tra học sinh đã có tài khoản chưa (Chặn CTV nhập bừa)
        User student = userRepository.findUserByEmailOrPhone(studentIdentifier)
                .orElseThrow(() -> new RuntimeException("Học sinh chưa đăng ký tài khoản Goalin. Vui lòng yêu cầu học sinh tạo tài khoản trước."));

        VerificationChannel channel = studentIdentifier.contains("@") ? VerificationChannel.EMAIL : VerificationChannel.SMS;
        // 2. Tạo mã OTP 6 số ngẫu nhiên
        String otpCode = String.format("%06d", new Random().nextInt(999999));

        // 3. Lưu vào DB
        VerificationCode verificationCode = VerificationCode.builder()
                .identifier(studentIdentifier)
                .channel(channel)
                .code(otpCode)
                .isUsed(false)
                .expiryTime(LocalDateTime.now().plusMinutes(15)) // OTP sống 15 phút
                .attemptCount(0)
                .build();

        verificationCodeRepository.save(verificationCode);

        // 4. Bắn sự kiện gửi SMS/Email thật (Team dev sẽ xử lý đoạn Kafka/Email Service ở đây)
        System.out.println("Đã gửi OTP " + otpCode + " tới học sinh: " + studentIdentifier);
    }

    @Override
    @Transactional
    public Long verifyOtpAndCreateLead(AffiliateVerifyAddRequest request, Long affiliateId) {
        // 1. Tìm User
        User student = userRepository.findUserByEmailOrPhone(request.getStudentIdentifier())
                .orElseThrow(() -> new RuntimeException("Học sinh không tồn tại"));

        if (crmLeadRepository.findFirstByStudentId(student.getId()) != null) {
            throw new RuntimeException("Học sinh này đã tồn tại trong hệ thống Khách hàng (CRM) từ trước. Không thể nạp trùng lặp!");
        }

        // 2. Tìm OTP mới nhất và check tính hợp lệ
        VerificationCode otpRecord = verificationCodeRepository
                .findTopByIdentifierAndChannelOrderByCreatedAtDesc(request.getStudentIdentifier(), "CRM_AFFILIATE")
                .orElseThrow(() -> new RuntimeException("Mã OTP không tồn tại"));

        if (otpRecord.getIsUsed()) {
            throw new RuntimeException("Mã OTP đã được sử dụng");
        }
        if (otpRecord.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã OTP đã hết hạn");
        }
        if (!otpRecord.getCode().equals(request.getOtpCode())) {
            throw new RuntimeException("Mã OTP không chính xác");
        }

        // 3. Đánh dấu OTP đã dùng
        otpRecord.setIsUsed(true);
        verificationCodeRepository.save(otpRecord);

        String pipelineIdStr = systemConfigRepository.findByKey("CRM_PIPELINE_AFFILIATE")
                .map(SystemConfig::getValue)
                .orElse("2"); // Mặc định là 2 nếu chưa cấu hình

        Long pipelineId = Long.parseLong(pipelineIdStr);

        Long firstStageId = crmStageRepository.findFirstByPipelineIdOrderByOrderIndexAsc(pipelineId)
                .map(CrmStage::getId)
                .orElseThrow(() -> new RuntimeException("Luồng CTV chưa được cấu hình các bước."));

        // Tạo Lead
        CrmLead newLead = CrmLead.builder()
                .studentId(student.getId())
                .serviceId(request.getServiceId()) // 🌟 Lấy từ Request CTV vừa chọn
                .pipelineId(pipelineId)
                .stageId(firstStageId)
                .assignedTo(affiliateId)
                .referrerAffiliateId(affiliateId)
                .build();

        return crmLeadRepository.save(newLead).getId();
    }
}