package org.example.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpdateProfileImageRequest {
    @NotBlank(message = "Profile image URL is required")
    private String profileImageUrl;
}