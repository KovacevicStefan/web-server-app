package com.test.webServerApp.service;

import com.test.webServerApp.exception.ResourceNotFoundException;
import com.test.webServerApp.model.Message;
import com.test.webServerApp.repository.MessageRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@AllArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;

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
            return new RuntimeException("Message not found");
        });
    }

    @Transactional
    public Message postMessage(Message message) {
        return messageRepository.save(message);
    }

}
