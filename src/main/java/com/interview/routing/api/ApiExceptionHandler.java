package com.interview.routing.api;

import com.interview.routing.api.dto.ErrorResponse;
import com.interview.routing.domain.exception.CountryDataUnavailableException;
import com.interview.routing.domain.exception.InvalidCountryCodeException;
import com.interview.routing.domain.exception.RouteNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
@Slf4j
public class ApiExceptionHandler {

    private static final String UNEXPECTED_SERVER_ERROR_MESSAGE = "Unexpected server error";
    private static final String BAD_REQUEST_LOG_TEMPLATE = "Bad request: {}";
    private static final String ROUTE_NOT_FOUND_LOG_TEMPLATE = "Route not found: {}";
    private static final String COUNTRY_DATA_UNAVAILABLE_LOG_TEMPLATE = "Country data unavailable: {}";

    @ExceptionHandler({
        InvalidCountryCodeException.class,
        ConstraintViolationException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception exception) {
        log.warn(BAD_REQUEST_LOG_TEMPLATE, exception.getMessage());
        return build(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(RouteNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRouteNotFound(RouteNotFoundException exception) {
        log.warn(ROUTE_NOT_FOUND_LOG_TEMPLATE, exception.getMessage());
        return build(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(CountryDataUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleDataUnavailable(CountryDataUnavailableException exception) {
        log.error(COUNTRY_DATA_UNAVAILABLE_LOG_TEMPLATE, exception.getMessage(), exception);
        return build(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedError(Exception exception) {
        log.error(UNEXPECTED_SERVER_ERROR_MESSAGE, exception);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, UNEXPECTED_SERVER_ERROR_MESSAGE);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        ErrorResponse payload = new ErrorResponse(
            status.value(),
            status.getReasonPhrase(),
            message,
            Instant.now()
        );
        return ResponseEntity.status(status).body(payload);
    }
}
