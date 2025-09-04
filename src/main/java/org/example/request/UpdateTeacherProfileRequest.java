package org.example.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateTeacherProfileRequest {
    private String companyName;
    private String companyLogoUrl;
    private String bio;
    private String contactEmail;
    private String contactPhone;
}