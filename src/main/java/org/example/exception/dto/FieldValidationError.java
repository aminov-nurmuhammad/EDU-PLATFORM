package org.example.exception.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FieldValidationError {
    private String field;
    private Object rejectedValue;
    private String message;

    public FieldValidationError() {}

    public FieldValidationError(String field, Object rejectedValue, String message) {
        this.field = field;
        this.rejectedValue = rejectedValue;
        this.message = message;
    }

}
