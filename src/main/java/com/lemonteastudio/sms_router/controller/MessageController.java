package com.lemonteastudio.sms_router.controller;

import com.lemonteastudio.sms_router.dto.SendMessageRequest;
import com.lemonteastudio.sms_router.dto.SendMessageResponse;
import com.lemonteastudio.sms_router.model.Message;
import com.lemonteastudio.sms_router.model.MessageStatus;
import com.lemonteastudio.sms_router.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public ResponseEntity<SendMessageResponse> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        Message message = messageService.sendMessage(request);
        return ResponseEntity.ok(new SendMessageResponse(message.getId(), message.getStatus()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MessageStatus> getMessageStatusById(@PathVariable String id) {
        MessageStatus status = messageService.getById(id).getStatus();
        return ResponseEntity.ok(status);
    }
}