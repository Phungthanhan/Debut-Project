package org.example.goalinproject.common.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseObject<T> {
    private int code;
    private String message;
    private T data;

    public ResponseObject(T data, HttpStatus status, String message) {
        this.code = status.value();
        this.message = message;
        this.data = data;
    }

    public ResponseObject(T data, int code, String message) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
}