package com.it_tola.loan_origination_system.customeResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SimpleResponse<T> {
    private Boolean success;
    private String message;
    private Integer status;
    private T data;
    private LocalDateTime timeStamp;

    public static <T> SimpleResponse<T> success(HttpStatus status, String message, Boolean success, T data){
        return SimpleResponse.<T>builder()
                .success(success)
                .status(status != null ? status.value() : HttpStatus.OK.value())
                .message(message)
                .data(data)
                .timeStamp(LocalDateTime.now())
                .build();
    }
    public static <T> SimpleResponse<T> success(String message, T data){
        return SimpleResponse.<T>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .timeStamp(LocalDateTime.now())
                .build();
    }

    public static <T> SimpleResponse<T> success(Integer status ,String message){
        return SimpleResponse.<T>builder()
                .success(true)
                .status(status)
                .message(message)
                .data(null)
                .timeStamp(LocalDateTime.now())
                .build();
    }
}
