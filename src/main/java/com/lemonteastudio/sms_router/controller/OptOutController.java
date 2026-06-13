package com.lemonteastudio.sms_router.controller;

import com.lemonteastudio.sms_router.dto.OptOutResult;
import com.lemonteastudio.sms_router.storage.OptOutRegistry;
import com.lemonteastudio.sms_router.validation.PhoneNumberValidator;
import com.lemonteastudio.sms_router.validation.ValidPhoneNumber;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/optout")
public class OptOutController {

    private final OptOutRegistry optOutRegistry;

    public OptOutController(OptOutRegistry optOutRegistry) {
        this.optOutRegistry = optOutRegistry;
    }

    @PostMapping("/{phoneNumber}")
    public ResponseEntity<OptOutResult> optOut(@ValidPhoneNumber @PathVariable String phoneNumber) {
        OptOutResult result = optOutRegistry.addOptedNumber(PhoneNumberValidator.normalise(phoneNumber));
        return ResponseEntity.ok(result);
    }
}
