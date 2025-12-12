package com.madda.quotation.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidQuotationStatusException extends RuntimeException {

    public InvalidQuotationStatusException(String message) {
        super(message);
    }
}
