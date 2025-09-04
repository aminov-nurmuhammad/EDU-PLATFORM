package org.example.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class UnauthorizedException extends ApiException {
    private final String errorCode;

    public UnauthorizedException(String message) {
        this(message, "UNAUTHORIZED");
    }

    public UnauthorizedException(String message, String errorCode) {
        super(HttpStatus.UNAUTHORIZED, message);
        this.errorCode = errorCode;
    }

    public UnauthorizedException(String message, String errorCode, Throwable cause) {
        super(HttpStatus.UNAUTHORIZED, message, cause);
        this.errorCode = errorCode;
    }

}