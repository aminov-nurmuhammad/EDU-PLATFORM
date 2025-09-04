package org.example.exception;

import org.springframework.http.HttpStatus;

public class BadRequestException extends ApiException {
    private final String errorCode;

    public BadRequestException(String message) {
        this(message, "BAD_REQUEST");
    }

    public BadRequestException(String message, String errorCode) {
        super(HttpStatus.BAD_REQUEST, message);
        this.errorCode = errorCode;
    }

    public BadRequestException(String message, String errorCode, Throwable cause) {
        super(HttpStatus.BAD_REQUEST, message, cause);
        this.errorCode = errorCode;
    }

    @Override
    public String getErrorCode() {
        return errorCode;
    }
}