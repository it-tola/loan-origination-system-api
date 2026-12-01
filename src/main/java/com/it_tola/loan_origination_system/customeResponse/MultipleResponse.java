package com.it_tola.loan_origination_system.customeResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MultipleResponse<T> {
    private Boolean success;
    private Integer status;
    private String message;
    private List<T> content;
    private Integer number;
    private Integer size;
    private Integer totalPage;
    private Long totalElement;
    private Boolean hasNext;
    private Boolean hasPrevious;
    private LocalDateTime timeStamp;

    public static <T> MultipleResponse<T> success(HttpStatus status, String message, Page<T> data){
        return MultipleResponse.<T>builder()
                .success(true)
                .status(status.value())
                .message(message)
                .content(data.getContent())
                .number(data.getNumber())
                .size(data.getSize())
                .totalElement(data.getTotalElements())
                .totalPage(data.getTotalPages())
                .hasNext(data.hasNext())
                .hasPrevious(data.hasPrevious())
                .timeStamp(LocalDateTime.now())
                .build();
    }

    public static <T> MultipleResponse<T> success(String message,Page<T> data){
        return MultipleResponse.<T>builder()
                .success(true)
                .status(HttpStatus.OK.value())
                .message(message)
                .content(data.getContent())
                .number(data.getNumber())
                .size(data.getSize())
                .totalElement(data.getTotalElements())
                .totalPage(data.getTotalPages())
                .hasPrevious(data.hasPrevious())
                .hasNext(data.hasNext())
                .timeStamp(LocalDateTime.now())
                .build();
    }
}
