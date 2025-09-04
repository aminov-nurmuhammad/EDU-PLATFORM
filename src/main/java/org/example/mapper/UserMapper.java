package org.example.mapper;

import lombok.RequiredArgsConstructor;
import org.example.entity.User;
import org.example.entity.TeacherProfile;
import org.example.response.UserProfileDto;
import org.example.response.UserSummaryDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserMapper {

    public UserProfileDto toUserProfileDto(User user) {
        if (user == null) {
            return null;
        }

        return UserProfileDto.builder()
                .id(user.getId())
                .phoneNumber(user.getPhoneNumber())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .dateOfBirth(user.getDateOfBirth())
                .gender(user.getGender())
                .country(user.getCountry())
                .city(user.getCity())
                .profileImageUrl(user.getProfileImageUrl())
                .roles(user.getRoles())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public UserSummaryDto toUserSummaryDto(User user) {
        if (user == null) {
            return null;
        }

        return UserSummaryDto.builder()
                .id(user.getId())
                .fullName(user.getFirstName() + " " + user.getLastName())
                .profileImageUrl(user.getProfileImageUrl())
                .build();
    }

    public List<UserSummaryDto> toUserSummaryDtoList(List<User> users) {
        if (users == null) {
            return List.of();
        }

        return users.stream()
                .map(this::toUserSummaryDto)
                .collect(Collectors.toList());
    }


    public UserSummaryDto toUserSummaryDtoWithTeacherProfile(User user, TeacherProfile teacherProfile) {
        UserSummaryDto dto = toUserSummaryDto(user);
        if (dto != null && teacherProfile != null) {
            // Note: These fields need to exist in UserSummaryDto
            // dto.setTeacherProfileId(teacherProfile.getId());
            // dto.setTeacherRating(teacherProfile.getRating());
        }
        return dto;
    }
}
