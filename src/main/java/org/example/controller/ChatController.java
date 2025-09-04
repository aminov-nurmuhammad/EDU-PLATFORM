package org.example.controller;

import org.example.request.SendMessageRequest;
import org.example.request.StartChatRequest;
import org.example.request.StartCourseChatRequest;
import org.example.response.ChatDto;
import org.example.response.ChatSummaryDto;
import org.example.response.MessageDto;
import org.example.response.PageDto;
import org.example.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
public class ChatController {
    private final ChatService chatService;

    @GetMapping("/me")
    public ResponseEntity<List<ChatSummaryDto>> myChats() {
        return ResponseEntity.ok(chatService.getMyChats());
    }

    @PostMapping("/start")
    public ResponseEntity<ChatDto> startChat(@Valid @RequestBody StartChatRequest request) {
        return ResponseEntity.ok(chatService.startChat(request));
    }

    @PostMapping("/course/{courseId}/start")
    public ResponseEntity<ChatDto> startCourseChat(@PathVariable Long courseId, @Valid @RequestBody StartCourseChatRequest request) {
        return ResponseEntity.ok(chatService.startCourseChat(courseId, request));
    }

    @PostMapping("/{chatId}/messages")
    public ResponseEntity<MessageDto> sendMessage(@PathVariable Long chatId, @Valid @RequestBody SendMessageRequest request) {
        return ResponseEntity.ok(chatService.sendMessageToChat(chatId, request));
    }

    @DeleteMapping("/{chatId}/delete-for-me")
    public ResponseEntity<Void> deleteChatForMe(@PathVariable Long chatId) {
        chatService.deleteForCurrentUser(chatId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{chatId}/messages")
    public ResponseEntity<PageDto<MessageDto>> getMessages(@PathVariable Long chatId,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(chatService.getMessages(chatId, page, size));
    }
}