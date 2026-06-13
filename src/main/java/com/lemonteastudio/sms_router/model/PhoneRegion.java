package com.lemonteastudio.sms_router.model;

import java.util.Arrays;
import java.util.regex.Pattern;

public enum PhoneRegion {

    AU("+61", "^\\+61[0-9]{9}$"),
    NZ("+64", "^\\+64[0-9]{8,9}$"),
    OTHER(null, "^\\+[1-9][0-9]{6,14}$");


    private final String countryCode;
    private final Pattern pattern;

    PhoneRegion(String countryCode, String countryRegex) {
        this.countryCode = countryCode;
        this.pattern = Pattern.compile(countryRegex);
    }

    public boolean matches(String number) {
        return pattern.matcher(number).matches();
    }

    public static PhoneRegion detectRegion(String number) {
        return Arrays.stream(values())
                // exclude OTHER as it has no country code prefix
                .filter(region -> region.countryCode != null)
                // longest prefix first — prevents shorter codes matching before longer ones
                .sorted((a, b) -> b.countryCode.length() - a.countryCode.length())
                // find the first region whose country code matches the start of the number
                .filter(region -> number.startsWith(region.countryCode))
                .findFirst()
                // if no region matched, fall back to OTHER
                .orElse(OTHER);
    }
}
