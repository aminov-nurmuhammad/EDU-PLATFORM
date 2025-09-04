package org.example.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompleteProfileRequest {
    private Long userId;
    private String firstName;
    private String lastName;
    private Instant dateOfBirth;
    private String country;
    private String city;
    private String email;
}