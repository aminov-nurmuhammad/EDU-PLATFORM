package org.example.mapper;

import lombok.RequiredArgsConstructor;
import org.example.entity.TeacherProfile;
import org.example.entity.User;
import org.example.response.TeacherProfileDto;
import org.example.response.TeacherSummaryDto;
import org.example.response.TeacherStatsDto;
import org.example.response.JobCategoryDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TeacherMapper {

    private final UserMapper userMapper;

    public TeacherProfileDto toTeacherProfileDto(TeacherProfile teacherProfile) {
        if (teacherProfile == null) {
            return null;
        }

        User user = teacherProfile.getUser();
        return TeacherProfileDto.builder()
                .id(teacherProfile.getId())
                .userId(user.getId())
                .fullName(user.getFirstName() + " " + user.getLastName())
                .companyName(teacherProfile.getCompanyName())
                .companyLogoUrl(teacherProfile.getCompanyLogoUrl())
                .currentBalance(teacherProfile.getCurrentBalance())
                .totalEarned(teacherProfile.getTotalEarned())
                .build();
    }

    public TeacherSummaryDto toTeacherSummaryDto(TeacherProfile teacherProfile) {
        if (teacherProfile == null) {
            return null;
        }

        User user = teacherProfile.getUser();
        return TeacherSummaryDto.builder()
                .id(teacherProfile.getId())
                .fullName(user.getFirstName() + " " + user.getLastName())
                .profileImageUrl(user.getProfileImageUrl())
                .rating(teacherProfile.getRating())
                .ratingCount(0L) // Default value since field doesn't exist
                .jobCategories(teacherProfile.getJobCategories().stream()
                        .map(jobCategory -> JobCategoryDto.builder()
                                .id(jobCategory.getId())
                                .name(jobCategory.getName())
                                .build())
                        .collect(Collectors.toSet()))
                .build();
    }

    public List<TeacherSummaryDto> toTeacherSummaryDtoList(List<TeacherProfile> teacherProfiles) {
        if (teacherProfiles == null) {
            return List.of();
        }

        return teacherProfiles.stream()
                .map(this::toTeacherSummaryDto)
                .collect(Collectors.toList());
    }

    public TeacherStatsDto toTeacherStatsDto(TeacherProfile teacherProfile, 
                                           Long totalCourses, 
                                           Long totalStudents, 
                                           Long totalRevenue) {
        if (teacherProfile == null) {
            return null;
        }

        return TeacherStatsDto.builder()
                .totalCourses(totalCourses)
                .totalSales(totalStudents)
                .totalEarnings(teacherProfile.getCurrentBalance())
                .build();
    }
}
