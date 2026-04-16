package org.example.goalinproject.utils;

import org.example.goalinproject.common.response.ResponseObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;

    public class Helper {

    // Tạo ResponseEntity chuẩn từ ResponseObject
    public static ResponseEntity<?> createResponseEntity(ResponseObject<?> responseObject) {
        return new ResponseEntity<>(responseObject, org.springframework.http.HttpStatus.valueOf(responseObject.getCode()));
    }

    // Tạo Pageable chuẩn cho các API phân trang
    public static Pageable createPageable(int page, int size, String sortBy, String sortDir) {
        int pageNo = page > 0 ? page - 1 : 0; // Spring Data tính trang từ 0
        int pageSize = size > 0 ? size : 10;  // Mặc định 10 phần tử

        Sort.Direction direction = (sortDir != null && sortDir.equalsIgnoreCase("asc"))
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        String sortProperty = (sortBy != null && !sortBy.isEmpty()) ? sortBy : "id";

        return PageRequest.of(pageNo, pageSize, Sort.by(direction, sortProperty));
    }

    // Tiện ích append wildcard cho đường dẫn (dùng trong Security Config)
    public static String appendWildcard(String url) {
        return url + "/**";
    }
}