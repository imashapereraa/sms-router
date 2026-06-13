package com.lemonteastudio.sms_router.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;



@Documented
@Constraint(validatedBy = PhoneNumberValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPhoneNumber {
    // the error message returned when validation fails
    String message() default "must be a valid phone number";

    // required by Bean Validation spec - allows grouping of constraints
    Class<?>[] groups() default {};

    // required by Bean Validation spec - allows attaching metadata to constraints
    Class<? extends Payload>[] payload() default {};
}