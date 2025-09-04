package org.example.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends ApiException {
    private final String errorCode;

    public ForbiddenException(String message) {
        this(message, "FORBIDDEN");
    }

    public ForbiddenException(String message, String errorCode) {
        super(HttpStatus.FORBIDDEN, message);
        this.errorCode = errorCode;
    }

    public ForbiddenException(String message, String errorCode, Throwable cause) {
        super(HttpStatus.FORBIDDEN, message, cause);
        this.errorCode = errorCode;
    }

    @Override
    public String getErrorCode() {
        return errorCode;
    }
}