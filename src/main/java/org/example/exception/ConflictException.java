package org.example.exception;

import org.springframework.http.HttpStatus;

public class ConflictException extends ApiException {
    private final String errorCode;

    public ConflictException(String message) {
        this(message, "CONFLICT");
    }

    public ConflictException(String message, String errorCode) {
        super(HttpStatus.CONFLICT, message);
        this.errorCode = errorCode;
    }

    public ConflictException(String message, String errorCode, Throwable cause) {
        super(HttpStatus.CONFLICT, message, cause);
        this.errorCode = errorCode;
    }

    @Override
    public String getErrorCode() {
        return errorCode;
    }
}