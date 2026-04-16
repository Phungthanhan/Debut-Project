package org.example.goalinproject.class_service_management.dto.response;

import lombok.Builder;
import lombok.Data;
import org.apache.poi.ss.formula.functions.T;

import java.util.List;

@Data
@Builder
public class PageResponse<T> {
    private List<T> content;     // Danh sách dữ liệu (10 dòng)
    private int pageNo;          // Trang hiện tại
    private int pageSize;        // Kích thước trang
    private long totalElements;  // Tổng số bản ghi trong DB
    private int totalPages;
}
