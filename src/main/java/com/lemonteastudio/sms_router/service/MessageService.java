package com.lemonteastudio.sms_router.service;

import com.lemonteastudio.sms_router.dto.SendMessageRequest;
import com.lemonteastudio.sms_router.exception.MessageNotFoundException;
import com.lemonteastudio.sms_router.model.Message;
import com.lemonteastudio.sms_router.model.MessageStatus;
import com.lemonteastudio.sms_router.storage.MessageStorage;
import com.lemonteastudio.sms_router.storage.OptOutRegistry;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class MessageService {

    private final MessageStorage messageStorage;
    private final OptOutRegistry optOutRegistry;
    private final CarrierRoutingService carrierRoutingService;

    public MessageService(MessageStorage messageStorage, OptOutRegistry optOutRegistry, CarrierRoutingService carrierRoutingService) {
        this.messageStorage = messageStorage;
        this.optOutRegistry = optOutRegistry;
        this.carrierRoutingService = carrierRoutingService;
    }

    public Message sendMessage(SendMessageRequest request) {
        Message message = new Message(
                request.getDestinationNumber(),
                request.getContent(),
                request.getFormat(),
                MessageStatus.PENDING,
                null
        );
        messageStorage.save(message);

        if (optOutRegistry.isOptedOut(request.getDestinationNumber())) {
            message.setStatus(MessageStatus.BLOCKED);
        } else {
            message.setCarrier(carrierRoutingService.route(request.getDestinationNumber()));
            message.setStatus(MessageStatus.SENT);
            // simulates carrier delivery — in production this would be a client call to carrier
            message.setStatus(MessageStatus.DELIVERED);
        }

        messageStorage.save(message);
        return message;
    }


    public Message getById(String id) {
        return messageStorage.findById(id)
                .orElseThrow(() -> new MessageNotFoundException(id));
    }
}