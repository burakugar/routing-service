package com.interview.routing.config;

import java.util.regex.Pattern;

public final class RoutingConstants {

    public static final String COUNTRIES_PREFIX = "routing.countries";
    public static final String COUNTRIES_ENABLED_PROPERTY = COUNTRIES_PREFIX + ".enabled";
    public static final String TRUE_VALUE = "true";
    public static final String DEFAULT_COUNTRIES_URL =
        "https://raw.githubusercontent.com/mledoze/countries/master/countries.json";
    public static final String COUNTRY_CODE_REGEX = "^[A-Z]{3}$";
    public static final String COUNTRY_CODE_PATH_REGEX = "^[A-Za-z]{3}$";
    public static final Pattern COUNTRY_CODE_PATTERN = Pattern.compile(COUNTRY_CODE_REGEX);

    private RoutingConstants() {
    }
}
