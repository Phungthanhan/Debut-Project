package org.example.goalinproject.customer_relationship_management.service;

import org.example.goalinproject.entity.CrmBlacklist;
import java.util.List;

public interface CrmBlacklistService {

    /**
     * Lấy danh sách tất cả các liên hệ trong Blacklist
     */
    List<CrmBlacklist> getAllBlacklists();

    /**
     * Import hàng loạt email/SĐT vào Blacklist và tự động khóa Lead tương ứng
     */
    String importBlacklist(List<String> emails, String reason);

    /**
     * Xóa một liên hệ khỏi Blacklist (Mở khóa)
     */
    void removeFromBlacklist(Long id);
}