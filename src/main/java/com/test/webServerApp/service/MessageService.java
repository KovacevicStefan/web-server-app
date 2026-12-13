package com.test.webServerApp.service;

import com.test.webServerApp.email.Email;
import com.test.webServerApp.email.EmailService;
import com.test.webServerApp.exception.ResourceNotFoundException;
import com.test.webServerApp.model.Message;
import com.test.webServerApp.repository.MessageRepository;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final EmailService emailService;

    public List<Message> getAllMessages() {
        return messageRepository.findAll();
    }

    public Message getMessageById(Long id) {

        return messageRepository.findById(id).orElseThrow(() -> {
            return new ResourceNotFoundException("Message not found with id: " + id);
        });
    }

    public Message getLastMessage() {

        return messageRepository.findFirstByOrderByIdDesc().orElseThrow(() -> {
            return new ResourceNotFoundException("Message not found");
        });
    }

    @Transactional
    public Message postMessage(Message message) {
        if (message.getCreationDate() == null) {
            message.setCreationDate(LocalDateTime.now());
        }

        Message savedMessage = messageRepository.save(message);

        try {
            emailService.sendNotificationEmail();
        } catch (MessagingException e) {
            e.printStackTrace();
        }

        return savedMessage;
    }

    public void deleteMessageById(Long id) {
        if (!messageRepository.existsById(id)) {
            throw new ResourceNotFoundException("Message not found: " + id);
        }

        messageRepository.deleteById(id);
    }

}
