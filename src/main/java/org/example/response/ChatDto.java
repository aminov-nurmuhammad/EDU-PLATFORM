package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.Chat;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatDto {
    private Long id;
    private boolean groupChat;
    private Long relatedCourseId;
    private List<MessageDto> messages;

    public static ChatDto fromEntity(Chat c) {
        return ChatDto.builder().id(c.getId()).groupChat(c.isGroupChat()).relatedCourseId(c.getRelatedCourse() != null ? c.getRelatedCourse().getId() : null).build();
    }
}
