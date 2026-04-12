package org.example.goalinproject.class_service_management.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.ServicePackageRequest;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.class_service_management.service.ServicePackageService;
import org.example.goalinproject.entity.ClassType;
import org.example.goalinproject.entity.ServiceEntity;
import org.example.goalinproject.repository.ClassTypeRepository;
import org.example.goalinproject.repository.ServiceEntityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ServicePackageServiceImpl implements ServicePackageService {
    private final ServiceEntityRepository serviceRepository;
    private final ClassTypeRepository classTypeRepository;

    private void validateNoXSS(String input, String fieldName) {
        if (input != null && (input.contains("<") || input.contains(">"))) {
            throw new RuntimeException(fieldName + " không được chứa ký tự đặc biệt (<, >) để chống mã độc!");
        }
    }

    private void validateBusinessRules(ServicePackageRequest request) {
        validateNoXSS(request.getCode(), "Mã gói");
        validateNoXSS(request.getName(), "Tên gói");
        validateNoXSS(request.getDescription(), "Mô tả");

        if (request.getDefaultPrice() != null && request.getDefaultPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Học phí (Giá niêm yết) không được là số âm!");
        }
        if (request.getMinStudentCount() != null && request.getMinStudentCount() < 0) {
            throw new RuntimeException("Sĩ số tối thiểu không được là số âm!");
        }
        if (request.getTargetStudentCount() != null && request.getMinStudentCount() != null) {
            if (request.getTargetStudentCount() < request.getMinStudentCount()) {
                throw new RuntimeException("Sĩ số tối đa (Max) phải lớn hơn hoặc bằng Sĩ số tối thiểu (Min)!");
            }
        }
    }

    @Override
    @Transactional
    public ServiceEntity createService(ServicePackageRequest request) {
        validateBusinessRules(request); // 🔥 Bật khiên bảo vệ

        // Validate trùng Mã Gói (nếu Frontend có gửi code lên)
        if (request.getCode() != null && !request.getCode().trim().isEmpty()) {
            if (serviceRepository.existsByCode(request.getCode().trim())) {
                throw new RuntimeException("Mã gói dịch vụ này đã tồn tại, vui lòng chọn mã khác!");
            }
        }

        ClassType classType = classTypeRepository.findById(request.getClassTypeId())
                .orElseThrow(() -> new RuntimeException("Loại lớp học không tồn tại"));

        ServiceEntity service = ServiceEntity.builder()
                .code(request.getCode() != null ? request.getCode().trim() : null)
                .name(request.getName().trim())
                .description(request.getDescription())
                .classTypeId(classType.getId())
                .defaultPrice(request.getDefaultPrice())
                .targetStudentCount(request.getTargetStudentCount())
                .minStudentCount(request.getMinStudentCount())
                .isPublic(request.getIsPublic())
                .isActive(true)
                .feedbackFormId(request.getFeedbackFormId())
                .images(request.getImages())
                .build();

        return serviceRepository.save(service);
    }

    @Override
    public ServiceEntity getServiceDetail(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Gói dịch vụ không tồn tại"));
    }

    @Override
    @Transactional
    public ServiceEntity updateService(Long id, ServicePackageRequest request) {
        validateBusinessRules(request); // 🔥 Bật khiên bảo vệ

        ServiceEntity service = getServiceDetail(id);

        service.setName(request.getName().trim());
        service.setDescription(request.getDescription());
        service.setDefaultPrice(request.getDefaultPrice());
        service.setTargetStudentCount(request.getTargetStudentCount());
        service.setMinStudentCount(request.getMinStudentCount());
        service.setIsPublic(request.getIsPublic());
        service.setFeedbackFormId(request.getFeedbackFormId());

        if (request.getClassTypeId() != null) {
            ClassType classType = classTypeRepository.findById(request.getClassTypeId())
                    .orElseThrow(() -> new RuntimeException("Loại lớp học không tồn tại"));
            service.setClassTypeId(classType.getId());
        }
        service.setImages(request.getImages());
        return serviceRepository.save(service);
    }

    @Override
    @Transactional
    public void activateService(Long id) {
        ServiceEntity service = getServiceDetail(id);
        service.setIsActive(true);
        serviceRepository.save(service);
    }

    @Override
    @Transactional
    public void deactivateService(Long id) {
        ServiceEntity service = getServiceDetail(id);
        service.setIsActive(false);
        serviceRepository.save(service);
    }
    @Override
    public PageResponse<ServiceEntity> getAllPackages( int page, int size, String search, Long classTypeId, String priceRange, String studentSize, String sortStr) {
        Sort.Direction direction = Sort.Direction.DESC;
        if (sortStr != null && sortStr.toLowerCase().contains("asc")) {
            direction = Sort.Direction.ASC;
        }
        // Truyền Sort vào PageRequest
        PageRequest pageable = PageRequest.of(page - 1, size, Sort.by(direction, "createdAt"));

        // 🌟 3. MAP STRING FRONTEND THÀNH DỮ LIỆU ĐỂ QUERY DB
        BigDecimal minPrice = null, maxPrice = null;
        if ("under_1m".equals(priceRange)) maxPrice = new BigDecimal("1000000");
        else if ("1m_5m".equals(priceRange)) { minPrice = new BigDecimal("1000000"); maxPrice = new BigDecimal("5000000"); }
        else if ("over_5m".equals(priceRange)) minPrice = new BigDecimal("5000000");

        Integer minSizeObj = null, maxSizeObj = null;
        if ("small".equals(studentSize)) maxSizeObj = 9;
        else if ("medium".equals(studentSize)) { minSizeObj = 10; maxSizeObj = 30; }
        else if ("large".equals(studentSize)) minSizeObj = 31;

        // Xử lý từ khóa an toàn
        search = (search != null && !search.trim().isEmpty()) ? search.trim() : null;

        Page<ServiceEntity> pageData = serviceRepository.searchServices(
                classTypeId, search, minPrice, maxPrice, minSizeObj, maxSizeObj, pageable
        );

        return PageResponse.<ServiceEntity>builder()
                .content(pageData.getContent())
                .pageNo(page)
                .pageSize(size)
                .totalElements(pageData.getTotalElements())
                .totalPages(pageData.getTotalPages())
                .build();
    }
}
