package org.example.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResetPasswordRequest {
    @NotBlank(message = "Phone is required")
    private String phone;
    @NotBlank(message = "New password is required")
    private String newPassword;
    @NotBlank(message = "Verification code is required")
    private String code;
}