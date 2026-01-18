package org.example.goalinproject.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL) // Quan trọng: Nếu field nào null thì không trả về để tiết kiệm băng thông
public class ApiResponse<T> {

    @Builder.Default
    private int code = 1000; // Quy ước: 1000 là Thành công (Success)

    private String message;

    private T result; // Dữ liệu chính (LoginResponse, User, List<Class>...) sẽ nằm ở đây
}