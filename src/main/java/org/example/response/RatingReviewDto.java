package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.RatingReview;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RatingReviewDto {
    private Long id;
    private Long authorId;
    private String authorName;
    private int stars;
    private String text;
    private Instant createdAt;
    private Instant updatedAt;

    public static RatingReviewDto fromEntity(RatingReview r) {
        return RatingReviewDto.builder().id(r.getId()).authorId(r.getAuthor().getId()).authorName(r.getAuthor().getFirstName() + " " + r.getAuthor().getLastName()).stars(r.getStars()).text(r.getText()).createdAt(r.getCreatedAt()).updatedAt(r.getUpdatedAt()).build();
    }
}
