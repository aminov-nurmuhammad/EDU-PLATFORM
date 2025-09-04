package org.example.request;

import lombok.*;
import org.example.entity.enums.Gender;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUserProfileRequest {
    private String firstName;
    private String lastName;
    private Instant dateOfBirth;
    private String jobTitle;
    private String country;
    private String city;
    private Gender gender;
    private String profileImageUrl;
    private String email;
}