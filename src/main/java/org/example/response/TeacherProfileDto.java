package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.TeacherProfile;

import java.math.BigDecimal;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherProfileDto {
    private Long id;
    private Long userId;
    private String fullName;
    private String companyName;
    private String companyLogoUrl;
    private BigDecimal currentBalance;
    private BigDecimal totalEarned;
    private Set<JobCategoryDto> jobCategories;

    public static TeacherProfileDto fromEntity(TeacherProfile t) {
        return TeacherProfileDto.builder().id(t.getId()).userId(t.getUser().getId()).fullName(t.getUser().getFirstName() + " " + t.getUser().getLastName()).companyName(t.getCompanyName()).companyLogoUrl(t.getCompanyLogoUrl()).currentBalance(t.getCurrentBalance()).totalEarned(t.getTotalEarned()).build();
    }
}