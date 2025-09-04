package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.User;
import org.example.entity.enums.Gender;
import org.example.entity.enums.RoleType;

import java.time.Instant;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String email;
    private Instant dateOfBirth;
    private String jobTitle;
    private String country;
    private String city;
    private Gender gender;
    private String profileImageUrl;
    private Set<RoleType> roles;
    private Instant createdAt;
    private Instant updatedAt;

    public static UserProfileDto fromEntity(User u) {
        return UserProfileDto.builder()
                .id(u.getId())
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .phoneNumber(u.getPhoneNumber())
                .email(u.getEmail())
                .dateOfBirth(u.getDateOfBirth())
                .jobTitle(u.getJob())
                .country(u.getCountry())
                .city(u.getCity())
                .gender(u.getGender())
                .profileImageUrl(u.getProfileImageUrl())
                .roles(u.getRoles())
                .createdAt(u.getCreatedAt())
                .updatedAt(u.getUpdatedAt())
                .build();
    }
}