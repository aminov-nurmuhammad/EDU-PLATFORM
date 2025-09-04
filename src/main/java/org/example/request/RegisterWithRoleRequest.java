package org.example.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.enums.RoleType;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterWithRoleRequest {
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "\\+?[1-9]\\d{1,14}", message = "Invalid phone number format")
    private String phone;
    @NotBlank(message = "Password is required")
    private String password;
    private String firstName;
    private String lastName;
    @Email(message = "Invalid email format")
    private String email;
    @NotNull(message = "Role is required")
    private RoleType role;
}