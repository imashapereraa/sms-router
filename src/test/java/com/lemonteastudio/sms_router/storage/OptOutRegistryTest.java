package com.lemonteastudio.sms_router.storage;

import com.lemonteastudio.sms_router.dto.OptOutResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptOutRegistryTest {

    private OptOutRegistry optOutRegistry;

    @BeforeEach
    void setUp() {
        // fresh instance before each test so the registry is always empty
        optOutRegistry = new OptOutRegistry();
    }

    /*
        isOptedOut() tests
    */

    @Test
    void numberNotRegistered_shouldNotBeOptedOut() {
        assertFalse(optOutRegistry.isOptedOut("+61491570156"));
    }

    @Test
    void numberRegistered_shouldBeOptedOut() {
        optOutRegistry.addOptedNumber("+61491570156");
        assertTrue(optOutRegistry.isOptedOut("+61491570156"));
    }

    @Test
    void differentNumber_shouldNotBeAffectedByAnotherRegistration() {
        // registering one number should not affect other numbers
        optOutRegistry.addOptedNumber("+61491570156");
        assertFalse(optOutRegistry.isOptedOut("+6421234567"));
    }

    /*
        addOptedNumber() tests
    */

    @Test
    void firstRegistration_shouldReturnOptedOut() {
        OptOutResult result = optOutRegistry.addOptedNumber("+61491570156");
        assertEquals(OptOutResult.OPTED_OUT, result);
    }

    @Test
    void secondRegistration_shouldReturnAlreadyOptedOut() {
        // registering the same number twice should not throw and should return ALREADY_OPTED_OUT
        optOutRegistry.addOptedNumber("+61491570156");
        OptOutResult result = optOutRegistry.addOptedNumber("+61491570156");
        assertEquals(OptOutResult.ALREADY_OPTED_OUT, result);
    }

    @Test
    void secondRegistration_shouldNotChangeOptedOutStatus() {
        // calling add twice should not break the opted out state
        optOutRegistry.addOptedNumber("+61491570156");
        optOutRegistry.addOptedNumber("+61491570156");
        assertTrue(optOutRegistry.isOptedOut("+61491570156"));
    }
}
