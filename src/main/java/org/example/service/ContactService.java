package org.example.service;

import org.example.entity.ContactMessage;
import org.example.repository.ContactMessageRepository;
import org.example.request.ContactRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ContactService {
    private final ContactMessageRepository contactRepository;

    public void sendContact(ContactRequest request) {
        ContactMessage msg = new ContactMessage();
        msg.setFullName(request.getFullName());
        msg.setEmail(request.getEmail());
        msg.setPhone(request.getPhone());
        msg.setMessage(request.getMessage());
        msg.setCreatedAt(Instant.now());
        contactRepository.save(msg);
    }
}