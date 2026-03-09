package org.example.goalinproject.enrollment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.goalinproject.entity.ServiceEntity;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceQueryResult {
    private ServiceEntity service;
    private String classTypeName;
}
