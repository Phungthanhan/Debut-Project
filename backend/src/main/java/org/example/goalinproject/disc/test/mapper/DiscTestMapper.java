package org.example.goalinproject.disc.test.mapper;

import org.example.goalinproject.disc.test.dto.response.DiscTemplateResponse;
import org.example.goalinproject.entity.DiscTest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring") // Để Spring tự Inject được
public interface DiscTestMapper {

    DiscTestMapper INSTANCE = Mappers.getMapper(DiscTestMapper.class);

    // Map từ Entity sang DTO Response cho Client
    @Mapping(target = "totalQuestions", expression = "java(test.getQuestions() != null ? test.getQuestions().size() : 0)")
    @Mapping(target = "estimatedDuration", constant = "15") // Hoặc lấy từ DB nếu có
    DiscTemplateResponse toDiscTemplateResponse(DiscTest test);
}