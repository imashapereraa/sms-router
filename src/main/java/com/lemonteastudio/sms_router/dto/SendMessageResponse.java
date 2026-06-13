package com.lemonteastudio.sms_router.dto;

import com.lemonteastudio.sms_router.model.MessageStatus;

import java.util.UUID;

public class SendMessageResponse {

    private final UUID id;
    private final MessageStatus status;

    public SendMessageResponse(UUID id, MessageStatus status) {
        this.id = id;
        this.status = status;
    }

    /*
    Getters
   */

    public UUID getId() {
        return id;
    }

    public MessageStatus getStatus() {
        return status;
    }
}
