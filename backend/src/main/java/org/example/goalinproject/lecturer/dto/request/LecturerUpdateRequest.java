package org.example.goalinproject.lecturer.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.security.cert.Certificate;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LecturerUpdateRequest {
    private String avatar;
    private String fullName;
    private String phone;
    private String cvUrl;
    private String address;
    private List<Map<String, Object>> certificates;
}
