package com.it_tola.loan_origination_system.Exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ResourceNotFoundhandler extends RuntimeException{
    private final HttpStatus httpStatus;
    public ResourceNotFoundhandler(String message){
        super( message);
        this.httpStatus = HttpStatus.NOT_FOUND;
    }
}
