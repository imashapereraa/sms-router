package com.lemonteastudio.sms_router.controller;

import com.lemonteastudio.sms_router.dto.OptOutResult;
import com.lemonteastudio.sms_router.storage.OptOutRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OptOutControllerTest {

    @Mock
    private OptOutRegistry optOutRegistry;

    private OptOutController optOutController;

    @BeforeEach
    void setUp() {
        optOutController = new OptOutController(optOutRegistry);
    }

    /*
        POST /optout/{phoneNumber} tests
    */

    @Test
    void optOut_withNewNumber_shouldReturnOptedOut() {
        when(optOutRegistry.addOptedNumber("+61491570156")).thenReturn(OptOutResult.OPTED_OUT);

        ResponseEntity<OptOutResult> response = optOutController.optOut("+61491570156");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(OptOutResult.OPTED_OUT, response.getBody());
    }

    @Test
    void optOut_withAlreadyOptedOutNumber_shouldReturnAlreadyOptedOut() {
        when(optOutRegistry.addOptedNumber("+61491570156")).thenReturn(OptOutResult.ALREADY_OPTED_OUT);

        ResponseEntity<OptOutResult> response = optOutController.optOut("+61491570156");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(OptOutResult.ALREADY_OPTED_OUT, response.getBody());
    }
}
