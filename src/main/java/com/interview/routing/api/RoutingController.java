package com.interview.routing.api;

import com.interview.routing.api.dto.RouteResponse;
import com.interview.routing.application.RoutingService;
import com.interview.routing.config.RoutingConstants;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping(RoutingController.ROUTING_BASE_PATH)
@Validated
@RequiredArgsConstructor
@Slf4j
public class RoutingController {

    static final String ROUTING_BASE_PATH = "/routing";
    static final String ROUTE_BY_COUNTRIES_PATH = "/{origin}/{destination}";
    static final String ORIGIN_CODE_VALIDATION_MESSAGE = "origin must be a 3-letter country code";
    static final String DESTINATION_CODE_VALIDATION_MESSAGE = "destination must be a 3-letter country code";
    private static final String ROUTING_REQUEST_RECEIVED_LOG = "Routing request received: origin={}, destination={}";
    private static final String ROUTING_REQUEST_COMPLETED_LOG =
        "Routing request completed: origin={}, destination={}, hops={}";

    private static final CacheControl ROUTE_CACHE_CONTROL =
        CacheControl.maxAge(1, TimeUnit.HOURS).cachePublic();

    private final RoutingService routingService;

    @GetMapping(ROUTE_BY_COUNTRIES_PATH)
    public ResponseEntity<RouteResponse> route(
        @PathVariable
        @Pattern(regexp = RoutingConstants.COUNTRY_CODE_PATH_REGEX, message = ORIGIN_CODE_VALIDATION_MESSAGE)
        String origin,
        @PathVariable
        @Pattern(
            regexp = RoutingConstants.COUNTRY_CODE_PATH_REGEX,
            message = DESTINATION_CODE_VALIDATION_MESSAGE
        )
        String destination
    ) {
        log.debug(ROUTING_REQUEST_RECEIVED_LOG, origin, destination);
        RouteResponse response = new RouteResponse(routingService.findRoute(origin, destination));
        log.debug(ROUTING_REQUEST_COMPLETED_LOG, origin, destination, response.route().size());
        return ResponseEntity.ok()
            .cacheControl(ROUTE_CACHE_CONTROL)
            .body(response);
    }
}
