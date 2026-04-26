package org.example.goalinproject.customer_relationship_management.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.customer_relationship_management.service.CrmBlacklistService;
import org.example.goalinproject.entity.CrmBlacklist;
import org.example.goalinproject.entity.CrmLead;
import org.example.goalinproject.repository.CrmBlacklistRepository;
import org.example.goalinproject.repository.CrmLeadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrmBlacklistServiceImpl implements CrmBlacklistService {

    private final CrmBlacklistRepository blacklistRepository;
    private final CrmLeadRepository leadRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CrmBlacklist> getAllBlacklists() {
        return blacklistRepository.findAll();
    }

    @Override
    @Transactional
    public String importBlacklist(List<String> emails, String reason) {
        if (emails == null || emails.isEmpty()) {
            return "Danh sách email trống.";
        }

        int addedCount = 0;
        for (String email : emails) {
            if (email == null || email.trim().isEmpty()) {
                continue;
            }

            String trimmedEmail = email.trim().toLowerCase();

            if (!blacklistRepository.existsByEmailOrPhone(trimmedEmail)) {
                CrmBlacklist blacklist = CrmBlacklist.builder()
                        .emailOrPhone(trimmedEmail)
                        .reason(reason != null && !reason.trim().isEmpty() ? reason : "Import thủ công từ Admin")
                        .build();
                blacklistRepository.save(blacklist);
                addedCount++;

                leadRepository.disableSubscriptionByRawEmail(trimmedEmail);
            }
        }

        log.info("✅ Đã xử lý import Blacklist: Thêm mới {} địa chỉ.", addedCount);
        return "Đã thêm " + addedCount + " địa chỉ vào danh sách đen.";
    }

    @Override
    @Transactional
    public void removeFromBlacklist(Long id) {
        blacklistRepository.findById(id).ifPresent(blacklist -> {
            String identifier = blacklist.getEmailOrPhone();
            blacklistRepository.delete(blacklist);
            log.info("🔓 Đã gỡ bỏ {} khỏi danh sách đen.", identifier);

            // 🌟 FIX BUG 3.3: Tự động BẬT LẠI quyền nhận Email cho khách hàng
            try {
                List<CrmLead> affectedLeads = leadRepository.findByEmailOrPhone(identifier, identifier);
                if (affectedLeads != null && !affectedLeads.isEmpty()) {
                    for (CrmLead lead : affectedLeads) {
                        lead.setIsSubscribedEmail(true);
                    }
                    leadRepository.saveAll(affectedLeads);
                    log.info("Tự động khôi phục quyền nhận Email cho {} khách hàng.", affectedLeads.size());
                }
            } catch (Exception e) {
                log.warn("⚠️ Có lỗi khi cố gắng bật lại cờ Email cho khách: {}", e.getMessage());
            }
        });
    }
}