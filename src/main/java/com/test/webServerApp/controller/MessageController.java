package com.test.webServerApp.controller;

import com.test.webServerApp.model.Message;
import com.test.webServerApp.service.MessageService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    @GetMapping
    public List<Message> getAllMessages() {
        return messageService.getAllMessages();
    }

    @GetMapping("/{id}")
    public Message getMessageById(@PathVariable Long id) {
        return messageService.getMessageById(id);
    }

    @GetMapping("/last")
    public Message getLastMessage() {
        return messageService.getLastMessage();
    }

    @PostMapping
    public Message addMessage(@RequestBody Message message) {
        return messageService.postMessage(message);
    }
}
