package org.example.goalinproject.crm.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.crm.dto.response.SaleStaffResponseDto;
import org.example.goalinproject.crm.service.CrmSaleService;
import org.example.goalinproject.entity.CrmSaleProfile;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.repository.CrmSaleProfileRepository;
import org.example.goalinproject.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CrmSaleServiceImpl implements CrmSaleService {

    private final UserRepository userRepository;
    private final CrmSaleProfileRepository saleProfileRepository;

    @Override
    public List<SaleStaffResponseDto> getSalesStaffList() {
        // 1. Lấy tất cả user có quyền CRM_LEAD_RECEIVE
        List<User> sales = userRepository.findAllSalesStaffByPermission();

        return sales.stream().map(user -> {
            // 2. Tìm profile cấu hình, nếu chưa có thì mặc định là true
            CrmSaleProfile profile = saleProfileRepository.findById(user.getId()).orElse(null);
            boolean isAuto = (profile == null) ? true : profile.getIsAutoReceive();

            // 3. Trả về DTO (Đã xóa bỏ hoàn toàn phần đếm số Lead)
            return SaleStaffResponseDto.builder()
                    .id(user.getId())
                    .email(user.getEmail())
                    .fullName(user.getFullName() != null ? user.getFullName() : user.getEmail())
                    .isAutoReceive(isAuto) // 🌟 IntelliJ sẽ hết báo đỏ ở đây
                    .build();
        }).toList();
    }

    @Override
    @Transactional
    public void toggleSaleAutoReceive(Long userId, boolean status) {
        CrmSaleProfile profile = saleProfileRepository.findById(userId)
                .orElse(CrmSaleProfile.builder().userId(userId).isAutoReceive(true).build());

        profile.setIsAutoReceive(status);
        saleProfileRepository.save(profile);
    }
}