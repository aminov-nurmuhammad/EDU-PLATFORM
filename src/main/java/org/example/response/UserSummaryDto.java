package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.User;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSummaryDto {
    private Long id;
    private String fullName;
    private String profileImageUrl;

    public static UserSummaryDto fromEntity(User u) {
        return new UserSummaryDto(u.getId(), u.getFirstName() + " " + u.getLastName(), u.getProfileImageUrl());
    }
}
