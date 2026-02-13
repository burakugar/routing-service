package com.interview.routing.domain.model;

public final class CountryCode {

    private CountryCode() {
    }

    public static String normalize(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? null : trimmed.toUpperCase();
    }
}
