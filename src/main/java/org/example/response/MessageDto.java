package org.example.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.Message;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageDto {
    private Long id;
    private Long chatId;
    private Long senderId;
    private String content;
    private Instant createdAt;

    public static MessageDto fromEntity(Message m) {
        return MessageDto.builder().id(m.getId()).chatId(m.getChat().getId()).senderId(m.getSender().getId()).content(m.getContent()).createdAt(m.getCreatedAt()).build();
    }
}
