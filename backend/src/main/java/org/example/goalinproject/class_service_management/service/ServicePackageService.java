package org.example.goalinproject.class_service_management.service;

import org.example.goalinproject.class_service_management.dto.request.ServicePackageRequest;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.entity.ServiceEntity;
import java.util.List;

public interface ServicePackageService {
    ServiceEntity createService(ServicePackageRequest request);

    ServiceEntity getServiceDetail(Long id);

    ServiceEntity updateService(Long id, ServicePackageRequest request);

    void activateService(Long id);

    void deactivateService(Long id);

    PageResponse<ServiceEntity> getAllPackages(int page, int size, String search, Long classTypeId, String priceRange, String studentSize, String sortStr);
}
