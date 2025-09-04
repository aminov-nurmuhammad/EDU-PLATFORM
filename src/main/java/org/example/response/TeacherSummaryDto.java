package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.TeacherProfile;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherSummaryDto {
    private Long id;
    private String fullName;
    private String profileImageUrl;
    private Double rating;
    private Long ratingCount;
    private Set<JobCategoryDto> jobCategories;

    public static TeacherSummaryDto fromEntity(TeacherProfile t) {
        return TeacherSummaryDto.builder().id(t.getId()).fullName(t.getUser().getFirstName() + " " + t.getUser().getLastName()).build();
    }
}