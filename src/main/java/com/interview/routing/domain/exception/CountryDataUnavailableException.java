package com.interview.routing.domain.exception;

public final class CountryDataUnavailableException extends RuntimeException {

    public CountryDataUnavailableException(String message) {
        super(message);
    }

    public CountryDataUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
