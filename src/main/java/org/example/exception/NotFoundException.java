package org.example.exception;

import org.springframework.http.HttpStatus;

public class NotFoundException extends ApiException {
    private final String errorCode;

    public NotFoundException(String message) {
        this(message, "NOT_FOUND");
    }

    public NotFoundException(String message, String errorCode) {
        super(HttpStatus.NOT_FOUND, message);
        this.errorCode = errorCode;
    }

    public NotFoundException(String message, String errorCode, Throwable cause) {
        super(HttpStatus.NOT_FOUND, message, cause);
        this.errorCode = errorCode;
    }

    @Override
    public String getErrorCode() {
        return errorCode;
    }
}