package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Chat;
import org.example.entity.ChatParticipant;
import org.example.entity.Message;
import org.example.entity.User;
import org.example.repository.ChatParticipantRepository;
import org.example.repository.ChatRepository;
import org.example.repository.CourseRepository;
import org.example.repository.MessageRepository;
import org.example.repository.UserRepository;
import org.example.request.SendMessageRequest;
import org.example.request.StartChatRequest;
import org.example.request.StartCourseChatRequest;
import org.example.response.ChatDto;
import org.example.response.ChatSummaryDto;
import org.example.response.MessageDto;
import org.example.response.PageDto;
import org.example.util.JwtService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatRepository chatRepository;
    private final ChatParticipantRepository participantRepository;
    private final MessageRepository messageRepository;
    private final JwtService jwtService;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public List<ChatSummaryDto> getMyChats() {
        User u = jwtService.getCurrentUser();
        return participantRepository.findByUserId(u.getId()).stream().map(ChatSummaryDto::fromEntity).collect(Collectors.toList());
    }

    @Transactional
    public ChatDto startChat(StartChatRequest request) {
        User current = jwtService.getCurrentUser();
        User target = userRepository.findById(request.getTargetUserId()).orElseThrow();
        Chat chat = new Chat();
        chat.setGroupChat(false);
        chatRepository.save(chat);
        ChatParticipant p1 = new ChatParticipant();
        p1.setChat(chat);
        p1.setUser(current);
        participantRepository.save(p1);
        ChatParticipant p2 = new ChatParticipant();
        p2.setChat(chat);
        p2.setUser(target);
        participantRepository.save(p2);
        Message m = new Message();
        m.setChat(chat);
        m.setSender(current);
        m.setContent(request.getInitialMessage());
        m.setCreatedAt(Instant.now());
        messageRepository.save(m);
        return ChatDto.fromEntity(chat);
    }

    @Transactional
    public ChatDto startCourseChat(Long courseId, StartCourseChatRequest request) {
        Chat chat = chatRepository.findByRelatedCourseId(courseId).orElseGet(() -> {
            Chat c = new Chat();
            c.setGroupChat(true);
            c.setRelatedCourse(courseRepository.findById(courseId).get());
            return chatRepository.save(c);
        });
        return ChatDto.fromEntity(chat);
    }

    @Transactional
    public MessageDto sendMessageToChat(Long chatId, SendMessageRequest request) {
        Chat chat = chatRepository.findById(chatId).orElseThrow();
        User sender = jwtService.getCurrentUser();
        Message m = new Message();
        m.setChat(chat);
        m.setSender(sender);
        m.setContent(request.getText());
        m.setCreatedAt(Instant.now());
        messageRepository.save(m);
        return MessageDto.fromEntity(m);
    }

    @Transactional
    public void deleteForCurrentUser(Long chatId) {
        User u = jwtService.getCurrentUser();
        ChatParticipant p = participantRepository.findByChatIdAndUserId(chatId, u.getId()).orElseThrow();
        p.setDeletedForUser(true);
        participantRepository.save(p);
    }

    public PageDto<MessageDto> getMessages(Long chatId, int page, int size) {
        Pageable p = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<Message> pg = messageRepository.findByChatIdAndDeletedForUserFalse(chatId, p);
        List<MessageDto> items = pg.getContent().stream().map(MessageDto::fromEntity).collect(Collectors.toList());
        return new PageDto<>(items, pg.getTotalElements(), pg.getNumber(), pg.getSize());
    }
}