package com.lemonteastudio.sms_router.storage;

import com.lemonteastudio.sms_router.dto.OptOutResult;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OptOutRegistry {

    private final Set<String> registry = ConcurrentHashMap.newKeySet();

    public OptOutResult addOptedNumber(String number) {
        boolean added = registry.add(number);
        return added ? OptOutResult.OPTED_OUT : OptOutResult.ALREADY_OPTED_OUT;
    }

    public boolean isOptedOut(String number) {
        return registry.contains(number);
    }
}