package com.maeteno.bookkeeping.backend.core.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResponseData<T> {
    private int code;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    public static <T> ResponseData<T> success(T data) {
        return new ResponseData<>(200, "success", data, LocalDateTime.now());
    }

    public static <T> ResponseData<T> success(String message, T data) {
        return new ResponseData<>(200, message, data, LocalDateTime.now());
    }

    public static <T> ResponseData<T> error(int code, String message) {
        return new ResponseData<>(code, message, null, LocalDateTime.now());
    }

    public static <T> ResponseData<T> error(String message) {
        return new ResponseData<>(500, message, null, LocalDateTime.now());
    }
}