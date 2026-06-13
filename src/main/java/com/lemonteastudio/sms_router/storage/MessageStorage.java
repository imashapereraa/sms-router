package com.lemonteastudio.sms_router.storage;

import com.lemonteastudio.sms_router.model.Message;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MessageStorage {

    private final ConcurrentHashMap<String, Message> storage = new ConcurrentHashMap<>();

    public void save(Message message) {
        storage.put(message.getId().toString(), message);
    }

    public Optional<Message> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }
}