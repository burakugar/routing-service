package com.interview.routing.api;

import com.interview.routing.api.dto.ErrorResponse;
import com.interview.routing.domain.exception.CountryDataUnavailableException;
import com.interview.routing.domain.exception.InvalidCountryCodeException;
import com.interview.routing.domain.exception.RouteNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ApiExceptionHandlerTest {

    private ApiExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new ApiExceptionHandler();
    }

    @Test
    void invalidCountryCodeReturnsBadRequest() {
        ResponseEntity<ErrorResponse> response =
            handler.handleBadRequest(new InvalidCountryCodeException("bad code"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(400);
        assertThat(response.getBody().message()).isEqualTo("bad code");
    }

    @Test
    void constraintViolationReturnsBadRequest() {
        ResponseEntity<ErrorResponse> response =
            handler.handleBadRequest(new ConstraintViolationException("validation failed", Set.of()));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void routeNotFoundReturnsBadRequest() {
        ResponseEntity<ErrorResponse> response =
            handler.handleRouteNotFound(new RouteNotFoundException("no route"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(400);
        assertThat(response.getBody().message()).isEqualTo("no route");
    }

    @Test
    void countryDataUnavailableReturnsServiceUnavailable() {
        ResponseEntity<ErrorResponse> response =
            handler.handleDataUnavailable(new CountryDataUnavailableException("data down"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(503);
        assertThat(response.getBody().message()).isEqualTo("data down");
    }

    @Test
    void unexpectedExceptionReturnsInternalServerError() {
        ResponseEntity<ErrorResponse> response =
            handler.handleUnexpectedError(new RuntimeException("boom"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(500);
        assertThat(response.getBody().message()).isEqualTo("Unexpected server error");
    }

    @Test
    void errorResponseContainsTimestamp() {
        ResponseEntity<ErrorResponse> response =
            handler.handleBadRequest(new InvalidCountryCodeException("test"));

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().timestamp()).isNotNull();
    }
}
