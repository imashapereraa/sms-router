package com.lemonteastudio.sms_router.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.lemonteastudio.sms_router.model.MessageFormat;
import com.lemonteastudio.sms_router.validation.PhoneNumberValidator;
import com.lemonteastudio.sms_router.validation.ValidPhoneNumber;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SendMessageRequest {

    @NotBlank
    @ValidPhoneNumber
    @JsonProperty("destination_number")
    private String destinationNumber;

    @NotBlank
    private String content;

    @NotNull
    private MessageFormat format;

    /*
    Getters
   */
    public String getDestinationNumber() {
        return destinationNumber;
    }

    public String getContent() {
        return content;
    }

    public MessageFormat getFormat() {
        return format;
    }

    /*
    Setters, including a validator to ensure destination numbers follow rules
    */
    public void setDestinationNumber(String destinationNumber) {
        this.destinationNumber = PhoneNumberValidator.normalise(destinationNumber);
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setFormat(MessageFormat format) {
        this.format = format;
    }

}
