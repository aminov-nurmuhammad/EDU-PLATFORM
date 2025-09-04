package org.example.exception.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FieldErrorDto {
    private String field;
    private String message;

    public FieldErrorDto() {}

    public FieldErrorDto(String field, String message) {
        this.field = field;
        this.message = message;
    }

}
