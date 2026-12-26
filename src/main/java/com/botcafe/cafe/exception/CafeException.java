package com.botcafe.cafe.exception;

import org.springframework.http.HttpStatus;

public class CafeException extends RuntimeException {

    private final HttpStatus status;

    public CafeException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
