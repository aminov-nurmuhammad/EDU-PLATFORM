package org.example.exception;

import org.springframework.http.HttpStatus;

public class TooManyRequestsException extends ApiException {
    private final String errorCode;

    public TooManyRequestsException(String message) {
        this(message, "TOO_MANY_REQUESTS");
    }

    public TooManyRequestsException(String message, String errorCode) {
        super(HttpStatus.TOO_MANY_REQUESTS, message);
        this.errorCode = errorCode;
    }

    public TooManyRequestsException(String message, String errorCode, Throwable cause) {
        super(HttpStatus.TOO_MANY_REQUESTS, message, cause);
        this.errorCode = errorCode;
    }

    @Override
    public String getErrorCode() {
        return errorCode;
    }
}