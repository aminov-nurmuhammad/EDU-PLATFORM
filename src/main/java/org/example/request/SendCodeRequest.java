package org.example.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SendCodeRequest {
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "\\+?[1-9]\\d{1,14}", message = "Invalid phone number format")
    private String phone;
}