package org.example.goalinproject.disc.admin.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class DiscImportResponse {
    private int total;
    private int success;
    private int failed;
    private List<String> errors; // (Optional) List các dòng lỗi để user biết mà sửa
}
