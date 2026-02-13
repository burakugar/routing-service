package com.interview.routing.domain.exception;

public final class InvalidCountryCodeException extends RuntimeException {

    public InvalidCountryCodeException(String message) {
        super(message);
    }
}
