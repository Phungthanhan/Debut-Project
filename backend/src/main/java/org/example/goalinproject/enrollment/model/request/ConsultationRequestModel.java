package org.example.goalinproject.enrollment.model.request;

import lombok.Data;

@Data
public class ConsultationRequestModel {
    private String fullName;
    private String phoneNumber;
    private String email;
    private String content;
    private String preferredTime;
    private Long serviceId;
}