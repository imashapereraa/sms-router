package com.lemonteastudio.sms_router.validation;

import com.lemonteastudio.sms_router.model.PhoneRegion;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PhoneNumberValidator implements ConstraintValidator<ValidPhoneNumber, String> {

    public static String normalise(String value) {
        if (value != null && !value.startsWith("+")) {
            return "+" + value;
        }
        return value;
    }

    /*
      Added a custom validator so that we can maintain validation
      logic with less fragility compared to a one shot regex
      whilst also being easier to add and maintain.
      Validation rules per region are defined in PhoneRegion ENUM.
      Documentation for this here TODO read a bit more on this later lol
      https://beanvalidation.org/2.0/spec/#constraintsdefinitionimplementation-constraintdefinition-examples
    -*/

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }
        String normalised = normalise(value);
        PhoneRegion region = PhoneRegion.detectRegion(normalised);
        return region.matches(normalised);
    }
}