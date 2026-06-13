package com.lemonteastudio.sms_router.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhoneRegionTest {

    /*
        detectRegion() tests
        Checks that we correctly identify which region a phone number belongs to
    */

    @Test
    void australianNumber_shouldDetectAsAU() {
        PhoneRegion region = PhoneRegion.detectRegion("+61491570156");
        assertEquals(PhoneRegion.AU, region);
    }

    @Test
    void newZealandNumber_shouldDetectAsNZ() {
        PhoneRegion region = PhoneRegion.detectRegion("+6421234567");
        assertEquals(PhoneRegion.NZ, region);
    }

    @Test
    void usNumber_shouldDetectAsOTHER() {
        // any number that isn't AU or NZ should fall back to OTHER
        PhoneRegion region = PhoneRegion.detectRegion("+12025550123");
        assertEquals(PhoneRegion.OTHER, region);
    }

    @Test
    void ukNumber_shouldDetectAsOTHER() {
        PhoneRegion region = PhoneRegion.detectRegion("+447911123456");
        assertEquals(PhoneRegion.OTHER, region);
    }

    /*
        matches() tests
        Checks that the regex pattern for each region accepts and rejects the right formats
    */

    @Test
    void validAustralianNumber_shouldMatch() {
        assertTrue(PhoneRegion.AU.matches("+61491570156"));
    }

    @Test
    void australianNumberTooShort_shouldNotMatch() {
        // AU requires exactly 9 digits after +61
        assertFalse(PhoneRegion.AU.matches("+6149157015"));
    }

    @Test
    void australianNumberTooLong_shouldNotMatch() {
        assertFalse(PhoneRegion.AU.matches("+614915701560"));
    }

    @Test
    void validNewZealandNumber_8digits_shouldMatch() {
        assertTrue(PhoneRegion.NZ.matches("+6421234567"));
    }

    @Test
    void validNewZealandNumber_9digits_shouldMatch() {
        // NZ allows 8 or 9 digits after +64
        assertTrue(PhoneRegion.NZ.matches("+64212345678"));
    }

    @Test
    void newZealandNumberTooShort_shouldNotMatch() {
        assertFalse(PhoneRegion.NZ.matches("+642123456"));
    }

    @Test
    void validOtherNumber_shouldMatch() {
        assertTrue(PhoneRegion.OTHER.matches("+12025550123"));
    }

    @Test
    void numberWithoutPlus_shouldNotMatchAnyRegion() {
        // all E.164 numbers must start with +
        assertFalse(PhoneRegion.AU.matches("61491570156"));
        assertFalse(PhoneRegion.NZ.matches("6421234567"));
        assertFalse(PhoneRegion.OTHER.matches("12025550123"));
    }

    @Test
    void numberWithLetters_shouldNotMatch() {
        assertFalse(PhoneRegion.AU.matches("+61abc570156"));
    }
}
