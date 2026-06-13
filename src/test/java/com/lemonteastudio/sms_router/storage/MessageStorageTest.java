package com.lemonteastudio.sms_router.storage;

import com.lemonteastudio.sms_router.model.Message;
import com.lemonteastudio.sms_router.model.MessageFormat;
import com.lemonteastudio.sms_router.model.MessageStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MessageStorageTest {

    private MessageStorage messageStorage;

    @BeforeEach
    void setUp() {
        // fresh instance before each test so the storage is always empty
        messageStorage = new MessageStorage();
    }

    /*
        Helper to build a basic valid message for use across tests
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
        findById() tests
    */

    @Test
    void unknownId_shouldReturnEmptyOptional() {
        Optional<Message> result = messageStorage.findById("unknown-id");
        assertTrue(result.isEmpty());
    }

    @Test
    void savedMessage_shouldBeFoundById() {
        Message message = buildMessage();
        messageStorage.save(message);

        Optional<Message> result = messageStorage.findById(message.getId().toString());
        assertTrue(result.isPresent());
        assertEquals(message.getId(), result.get().getId());
    }

    /*
        save() tests
    */

    @Test
    void savingTwoMessages_shouldNotOverwriteEachOther() {
        // each message has a unique UUID so they should coexist in storage
        Message first = buildMessage();
        Message second = buildMessage();

        messageStorage.save(first);
        messageStorage.save(second);

        assertTrue(messageStorage.findById(first.getId().toString()).isPresent());
        assertTrue(messageStorage.findById(second.getId().toString()).isPresent());
    }

    @Test
    void savedMessage_shouldRetainAllFields() {
        Message message = buildMessage();
        messageStorage.save(message);

        Message retrieved = messageStorage.findById(message.getId().toString()).get();
        assertEquals(message.getDestinationNumber(), retrieved.getDestinationNumber());
        assertEquals(message.getContent(), retrieved.getContent());
        assertEquals(message.getFormat(), retrieved.getFormat());
        assertEquals(message.getStatus(), retrieved.getStatus());
        assertEquals(message.getCarrier(), retrieved.getCarrier());
    }
}
