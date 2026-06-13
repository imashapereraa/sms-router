package com.lemonteastudio.sms_router.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Message {

    private final UUID id;
    private final String destinationNumber;
    private final String content;
    private final MessageFormat format;
    private MessageStatus status;
    private String carrier;
    private final LocalDateTime createdAt;

    public Message(String destinationNumber, String content, MessageFormat format, MessageStatus status, String carrier) {
        this.id = UUID.randomUUID();
        this.destinationNumber = destinationNumber;
        this.content = content;
        this.format = format;
        this.status = status;
        this.carrier = carrier;
        this.createdAt = LocalDateTime.now();
    }

    /*
      Setters for status and carrier as both are determined after creation —
      message starts as PENDING with no carrier, then transitions to SENT/BLOCKED
      once optout is checked and routing is resolved
  */

    public void setStatus(MessageStatus status) {
        this.status = status;
    }

    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    /*
            Getters
        */
    public UUID getId() {
        return id;
    }

    public String getDestinationNumber() {
        return destinationNumber;
    }

    public String getContent() {
        return content;
    }

    public MessageFormat getFormat() {
        return format;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public String getCarrier() {
        return carrier;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
