package com.it_tola.loan_origination_system.customeResponse;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse<T> {
    private Boolean success;
    private Integer status;
    private String message;
    private T errors;
    private LocalDateTime timeStamp;

    public static <T> ErrorResponse<T> errorResponse(HttpStatus status,String message , T errors){
        return ErrorResponse.<T>builder()
                .success(false)
                .message(message)
                .errors(errors)
                .status(status.value())
                .timeStamp(LocalDateTime.now())
                .build();

    }

    public static <T> ErrorResponse<T> errorResponse(HttpStatus status , String message){
        return ErrorResponse.<T>builder()
                .success(false)
                .status(status.value())
                .message(message)
                .errors(null)
                .timeStamp(LocalDateTime.now())
                .build();
    }

    public static <T> ErrorResponse<T> errorResponse(String message){
        return ErrorResponse.<T>builder()
                .success(false)
                .status(HttpStatus.BAD_REQUEST.value())
                .message(message)
                .timeStamp(LocalDateTime.now())
                .errors(null)
                .build();
    }

}
