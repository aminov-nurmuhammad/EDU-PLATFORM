package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.ChatParticipant;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatSummaryDto {
    private Long chatId;
    private Long otherUserId;
    private String otherFullName;
    private String otherAvatar;
    private String lastMessageSnippet;
    private Instant lastMessageAt;

    public static ChatSummaryDto fromEntity(ChatParticipant p) {
        return ChatSummaryDto.builder().chatId(p.getChat().getId()).otherUserId(p.getUser().getId()).otherFullName(p.getUser().getFirstName() + " " + p.getUser().getLastName()).otherAvatar(p.getUser().getProfileImageUrl()).lastMessageAt(p.getLastSeenAt()).build();
    }
}
