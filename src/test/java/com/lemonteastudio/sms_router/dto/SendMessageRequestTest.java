package com.lemonteastudio.sms_router.dto;

import com.lemonteastudio.sms_router.model.MessageFormat;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SendMessageRequestTest {

    /*
        The validator runs our @NotBlank, @NotNull and @ValidPhoneNumber annotations
        This is the same validator Spring uses internally — no need to start the whole app
    */
    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    /*
        Helpers to keep tests readable
    */

    private SendMessageRequest buildValidRequest() {
        SendMessageRequest request = new SendMessageRequest();
        request.setDestinationNumber("+61491570156");
        request.setContent("Hello world");
        request.setFormat(MessageFormat.SMS);
        return request;
    }

    private boolean hasNoViolations(SendMessageRequest request) {
        return validator.validate(request).isEmpty();
    }

    private boolean hasViolationOnField(SendMessageRequest request, String fieldName) {
        Set<ConstraintViolation<SendMessageRequest>> violations = validator.validate(request);
        return violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals(fieldName));
    }

    /*
        Valid request tests
    */

    @Test
    void validRequest_shouldPassValidation() {
        assertTrue(hasNoViolations(buildValidRequest()));
    }

    @Test
    void validAustralianNumber_shouldPassValidation() {
        SendMessageRequest request = buildValidRequest();
        request.setDestinationNumber("+61491570156");
        assertTrue(hasNoViolations(request));
    }

    @Test
    void validNewZealandNumber_shouldPassValidation() {
        SendMessageRequest request = buildValidRequest();
        request.setDestinationNumber("+6421234567");
        assertTrue(hasNoViolations(request));
    }

    /*
        Invalid phone number tests
    */

    @Test
    void missingPlusSign_shouldBeNormalisedAndPassValidation() {
        // the setter adds the + automatically so callers don't need to remember it
        SendMessageRequest request = buildValidRequest();
        request.setDestinationNumber("61491570156");
        assertTrue(hasNoViolations(request));
        assertEquals("+61491570156", request.getDestinationNumber());
    }

    @Test
    void phoneNumberWithLetters_shouldFailValidation() {
        SendMessageRequest request = buildValidRequest();
        request.setDestinationNumber("+61abc570156");
        assertTrue(hasViolationOnField(request, "destinationNumber"));
    }

    @Test
    void blankPhoneNumber_shouldFailValidation() {
        SendMessageRequest request = buildValidRequest();
        request.setDestinationNumber("");
        assertTrue(hasViolationOnField(request, "destinationNumber"));
    }

    /*
        Invalid content tests
    */

    @Test
    void blankContent_shouldFailValidation() {
        SendMessageRequest request = buildValidRequest();
        request.setContent("");
        assertTrue(hasViolationOnField(request, "content"));
    }

    @Test
    void nullContent_shouldFailValidation() {
        SendMessageRequest request = buildValidRequest();
        request.setContent(null);
        assertTrue(hasViolationOnField(request, "content"));
    }

    /*
        Invalid format tests
    */

    @Test
    void nullFormat_shouldFailValidation() {
        SendMessageRequest request = buildValidRequest();
        request.setFormat(null);
        assertTrue(hasViolationOnField(request, "format"));
    }
}
