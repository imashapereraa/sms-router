package com.lemonteastudio.sms_router.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MessageTest {

    /*
        Helper to build a basic valid message for use across tests
        Override individual fields in tests that need an invalid or different value
    */
    private Message buildMessage() {
        return new Message(
                "+61491570156",
                "Hello world",
                MessageFormat.SMS,
                MessageStatus.SENT,
                "Telstra"
        );
    }

    /*
        ID and timestamp generation tests
        These are generated server-side so the caller never needs to pass them in
    */

    @Test
    void newMessage_shouldAutoGenerateId() {
        Message message = buildMessage();
        assertNotNull(message.getId());
    }

    @Test
    void twoMessages_shouldHaveDifferentIds() {
        // each message must get a unique ID regardless of identical content
        Message first = buildMessage();
        Message second = buildMessage();
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void newMessage_shouldAutoGenerateCreatedAt() {
        Message message = buildMessage();
        assertNotNull(message.getCreatedAt());
    }

    /*
        Field storage tests
        Checks that constructor correctly stores what we pass in
    */

    @Test
    void newMessage_shouldStoreFieldsCorrectly() {
        Message message = buildMessage();
        assertEquals("+61491570156", message.getDestinationNumber());
        assertEquals("Hello world", message.getContent());
        assertEquals(MessageFormat.SMS, message.getFormat());
        assertEquals(MessageStatus.SENT, message.getStatus());
        assertEquals("Telstra", message.getCarrier());
    }

    /*
        Status mutation tests
        Status is the only mutable field — all others are final
    */

    @Test
    void setStatus_shouldUpdateStatus() {
        Message message = buildMessage();
        message.setStatus(MessageStatus.DELIVERED);
        assertEquals(MessageStatus.DELIVERED, message.getStatus());
    }

    @Test
    void blockedMessage_shouldAllowNullCarrier() {
        // when a message is blocked there is no carrier to assign
        Message message = new Message(
                "+61491570156",
                "Hello world",
                MessageFormat.SMS,
                MessageStatus.BLOCKED,
                null
        );
        assertNull(message.getCarrier());
        assertEquals(MessageStatus.BLOCKED, message.getStatus());
    }
}
