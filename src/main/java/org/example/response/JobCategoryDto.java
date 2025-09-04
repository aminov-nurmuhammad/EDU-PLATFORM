package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.JobCategory;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobCategoryDto {
    private Long id;
    private String name;
    private List<SubCategoryDto> subCategories;

    public static JobCategoryDto fromEntity(JobCategory c) {
        return JobCategoryDto.builder().id(c.getId()).name(c.getName()).build();
    }
}
