package org.example.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.enums.Language;

import java.math.BigDecimal;
import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCourseRequest {
    private String title;
    private String description;
    private BigDecimal price;
    private Language language;
    private List<Long> subCategoryIds;
    private List<String> hashtags;
    private List<String> whatsYouGet;
    private List<String> forWhom;
}
