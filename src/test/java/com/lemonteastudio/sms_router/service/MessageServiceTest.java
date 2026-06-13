package com.lemonteastudio.sms_router.service;

import com.lemonteastudio.sms_router.dto.SendMessageRequest;
import com.lemonteastudio.sms_router.exception.MessageNotFoundException;
import com.lemonteastudio.sms_router.model.Message;
import com.lemonteastudio.sms_router.model.MessageFormat;
import com.lemonteastudio.sms_router.model.MessageStatus;
import com.lemonteastudio.sms_router.storage.MessageStorage;
import com.lemonteastudio.sms_router.storage.OptOutRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessageServiceTest {

    /*
        Mockito creates fake versions of these dependencies so we can control
        what they return without needing a real database or carrier connection
    */
    @Mock
    private MessageStorage messageStorage;

    @Mock
    private OptOutRegistry optOutRegistry;

    @Mock
    private CarrierRoutingService carrierRoutingService;

    private MessageService messageService;

    @BeforeEach
    void setUp() {
        messageService = new MessageService(messageStorage, optOutRegistry, carrierRoutingService);
    }

    /*
        Helper to build a valid send request
    */
    private SendMessageRequest buildRequest(String destinationNumber) {
        SendMessageRequest request = new SendMessageRequest();
        request.setDestinationNumber(destinationNumber);
        request.setContent("Hello world");
        request.setFormat(MessageFormat.SMS);
        return request;
    }

    /*
        sendMessage() tests
    */

    @Test
    void sendToNonOptedOutNumber_shouldReturnDeliveredStatus() {
        // message transitions PENDING → SENT → DELIVERED in the synchronous flow
        when(optOutRegistry.isOptedOut("+61491570156")).thenReturn(false);
        when(carrierRoutingService.route("+61491570156")).thenReturn("Telstra");

        Message result = messageService.sendMessage(buildRequest("+61491570156"));

        assertEquals(MessageStatus.DELIVERED, result.getStatus());
    }

    @Test
    void sendToNonOptedOutNumber_shouldAssignCarrier() {
        when(optOutRegistry.isOptedOut("+61491570156")).thenReturn(false);
        when(carrierRoutingService.route("+61491570156")).thenReturn("Telstra");

        Message result = messageService.sendMessage(buildRequest("+61491570156"));

        assertEquals("Telstra", result.getCarrier());
    }

    @Test
    void sendToOptedOutNumber_shouldReturnBlockedStatus() {
        // tell the mock that this number IS opted out
        when(optOutRegistry.isOptedOut("+61491570156")).thenReturn(true);

        Message result = messageService.sendMessage(buildRequest("+61491570156"));

        assertEquals(MessageStatus.BLOCKED, result.getStatus());
    }

    @Test
    void sendToOptedOutNumber_shouldHaveNullCarrier() {
        // blocked messages have no carrier as they are never routed
        when(optOutRegistry.isOptedOut("+61491570156")).thenReturn(true);

        Message result = messageService.sendMessage(buildRequest("+61491570156"));

        assertNull(result.getCarrier());
    }

    @Test
    void sendMessage_shouldAlwaysPersistMessage() {
        // message is saved twice — once as PENDING, once after status is resolved
        when(optOutRegistry.isOptedOut("+61491570156")).thenReturn(true);

        messageService.sendMessage(buildRequest("+61491570156"));

        verify(messageStorage, times(2)).save(any(Message.class));
    }

    @Test
    void blockedMessage_shouldBeRetrievableById() {
        when(optOutRegistry.isOptedOut("+61491570156")).thenReturn(true);

        Message sent = messageService.sendMessage(buildRequest("+61491570156"));

        // simulate storage returning the saved message
        when(messageStorage.findById(sent.getId().toString())).thenReturn(Optional.of(sent));

        Message retrieved = messageService.getById(sent.getId().toString());
        assertEquals(MessageStatus.BLOCKED, retrieved.getStatus());
    }

    /*
        getById() tests
    */

    @Test
    void getById_withUnknownId_shouldThrowMessageNotFoundException() {
        when(messageStorage.findById("unknown-id")).thenReturn(Optional.empty());

        assertThrows(MessageNotFoundException.class, () -> messageService.getById("unknown-id"));
    }

    @Test
    void getById_withValidId_shouldReturnMessage() {
        Message message = new Message("+61491570156", "Hello world", MessageFormat.SMS, MessageStatus.SENT, "Telstra");
        when(messageStorage.findById(message.getId().toString())).thenReturn(Optional.of(message));

        Message result = messageService.getById(message.getId().toString());

        assertEquals(message.getId(), result.getId());
    }
}
