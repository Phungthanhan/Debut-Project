package org.example.goalinproject.profiles_roles.dto.request;
import lombok.Data;
import java.time.LocalDate;

@Data
public class StudentProfileUpdateRequest {
    private String fullName;
    private String phone;
    private String avatar;
    private LocalDate dateOfBirth; // Backend dùng LocalDate hoặc String tùy bạn setup
    private String schoolName;
    private String targetType;
}
