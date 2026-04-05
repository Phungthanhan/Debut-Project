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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.print.Pageable;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicePackageServiceImpl implements ServicePackageService {
    private final ServiceEntityRepository serviceRepository;
    private final ClassTypeRepository classTypeRepository;

    @Override
    @Transactional
    public ServiceEntity createService(ServicePackageRequest request) {
        ClassType classType = classTypeRepository.findById(request.getClassTypeId())
                .orElseThrow(() -> new RuntimeException("Loại lớp học không tồn tại"));

        ServiceEntity service = ServiceEntity.builder()
                .code(request.getCode())
                .name(request.getName())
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
        ServiceEntity service = getServiceDetail(id);

        service.setName(request.getName());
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
    public PageResponse<ServiceEntity> getAllPackages(int page, int size, String search) {
        // Lưu ý: Page trong Spring bắt đầu từ 0, nhưng FE thường gửi từ 1
        PageRequest pageable = PageRequest.of(page - 1, size);
        Page<ServiceEntity> pageData;
        if (search != null && !search.isEmpty()) {
            pageData = serviceRepository.findByNameContainingOrCodeContaining(search, search, pageable);
        } else {
            pageData = serviceRepository.findAll(pageable);
        }

        return PageResponse.<ServiceEntity>builder()
                .content(pageData.getContent())
                .pageNo(page)
                .pageSize(size)
                .totalElements(pageData.getTotalElements())
                .totalPages(pageData.getTotalPages())
                .build();
    }
}
