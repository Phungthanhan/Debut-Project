package org.example.goalinproject.lecturer_profiles.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LecturerUpdateRequest {
    private String avatar;

    @NotBlank(message = "Họ tên không được để trống")
    @Size(min = 6, max = 50, message = "Họ tên phải từ 6-50 ký tự")
    private String fullName;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(0|\\+84)(\\s|\\.)?((3[2-9])|(5[689])|(7[06-9])|(8[1-689])|(9[0-46-9]))(\\d)(\\s|\\.)?(\\d{3})(\\s|\\.)?(\\d{3})$",
            message = "Số điện thoại không đúng định dạng VN")
    private String phone;

    @NotBlank(message = "Địa chỉ không được để trống")
    private String address;

    // CV Url không bắt buộc, nhưng nếu có thì FE phải gửi link đã upload
    private String cvUrl;

    private List<Map<String, Object>> certificates;
}
