package com.lemonteastudio.sms_router.controller;

import com.lemonteastudio.sms_router.dto.SendMessageRequest;
import com.lemonteastudio.sms_router.dto.SendMessageResponse;
import com.lemonteastudio.sms_router.exception.MessageNotFoundException;
import com.lemonteastudio.sms_router.model.Message;
import com.lemonteastudio.sms_router.model.MessageFormat;
import com.lemonteastudio.sms_router.model.MessageStatus;
import com.lemonteastudio.sms_router.service.MessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageControllerTest {

    @Mock
    private MessageService messageService;

    private MessageController messageController;

    @BeforeEach
    void setUp() {
        messageController = new MessageController(messageService);
    }

    /*
        POST /messages tests
    */

    @Test
    void sendMessage_shouldReturn200WithIdAndStatus() {
        Message message = new Message("+61491570156", "Hello world", MessageFormat.SMS, MessageStatus.DELIVERED, "Telstra");
        when(messageService.sendMessage(any(SendMessageRequest.class))).thenReturn(message);

        SendMessageRequest request = new SendMessageRequest();
        request.setDestinationNumber("+61491570156");
        request.setContent("Hello world");
        request.setFormat(MessageFormat.SMS);

        ResponseEntity<SendMessageResponse> response = messageController.sendMessage(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody().getId());
        assertEquals(MessageStatus.DELIVERED, response.getBody().getStatus());
    }

    /*
        GET /messages/{id} tests
    */

    @Test
    void getMessageStatus_withValidId_shouldReturn200WithStatus() {
        Message message = new Message("+61491570156", "Hello world", MessageFormat.SMS, MessageStatus.DELIVERED, "Telstra");
        when(messageService.getById(message.getId().toString())).thenReturn(message);

        ResponseEntity<MessageStatus> response = messageController.getMessageStatusById(message.getId().toString());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MessageStatus.DELIVERED, response.getBody());
    }

    @Test
    void getMessageStatus_withUnknownId_shouldThrowMessageNotFoundException() {
        when(messageService.getById("unknown-id")).thenThrow(new MessageNotFoundException("unknown-id"));

        assertThrows(MessageNotFoundException.class, () -> messageController.getMessageStatusById("unknown-id"));
    }
}
