package com.madda.quotation.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class QuotationNotFoundException extends RuntimeException {

    public QuotationNotFoundException(String message) {
        super(message);
    }
}
