package com.lemonteastudio.sms_router.service;

import com.lemonteastudio.sms_router.model.PhoneRegion;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CarrierRoutingService {

    private final AtomicInteger auCounter = new AtomicInteger(0);

    public String route(String phoneNumber) {
        PhoneRegion region = PhoneRegion.detectRegion(phoneNumber);

        return switch (region) {
            case AU -> auCounter.getAndUpdate(n -> (n + 1) % 2) == 0 ? "Telstra" : "Optus";
            case NZ -> "Spark";
            case OTHER -> "Global";
        };
    }
}


