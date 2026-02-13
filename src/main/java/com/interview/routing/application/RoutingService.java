package com.interview.routing.application;

import com.interview.routing.config.RoutingConstants;
import com.interview.routing.domain.exception.InvalidCountryCodeException;
import com.interview.routing.domain.model.CountryCode;
import com.interview.routing.domain.exception.RouteNotFoundException;
import com.interview.routing.domain.model.CountryGraph;
import com.interview.routing.domain.port.CountryGraphProvider;
import com.interview.routing.domain.route.RouteFinder;
import com.interview.routing.domain.route.RouteSearchResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoutingService {

    private static final String UNKNOWN_ORIGIN_TEMPLATE = "Unknown origin country code: %s";
    private static final String UNKNOWN_DESTINATION_TEMPLATE = "Unknown destination country code: %s";
    private static final String NO_ROUTE_TEMPLATE = "No land route found between %s and %s";
    private static final String NULL_COUNTRY_CODE_MESSAGE = "Country code cannot be null";
    private static final String INVALID_COUNTRY_CODE_TEMPLATE = "Invalid country code format: %s";
    private static final String UNKNOWN_ORIGIN_LOG_TEMPLATE = "Route request rejected: unknown origin country code {}";
    private static final String UNKNOWN_DESTINATION_LOG_TEMPLATE =
        "Route request rejected: unknown destination country code {}";
    private static final String ROUTE_FOUND_LOG_TEMPLATE = "Route found between {} and {} with {} hop(s)";

    private final CountryGraphProvider countryGraphProvider;
    private final RouteFinder routeFinder;

    public List<String> findRoute(String origin, String destination) {
        String normalizedOrigin = normalizeCountryCode(origin);
        String normalizedDestination = normalizeCountryCode(destination);

        CountryGraph graph = countryGraphProvider.currentGraph();

        if (!graph.containsCountry(normalizedOrigin)) {
            log.warn(UNKNOWN_ORIGIN_LOG_TEMPLATE, normalizedOrigin);
            throw new InvalidCountryCodeException(UNKNOWN_ORIGIN_TEMPLATE.formatted(normalizedOrigin));
        }

        if (!graph.containsCountry(normalizedDestination)) {
            log.warn(UNKNOWN_DESTINATION_LOG_TEMPLATE, normalizedDestination);
            throw new InvalidCountryCodeException(UNKNOWN_DESTINATION_TEMPLATE.formatted(normalizedDestination));
        }

        RouteSearchResult route = routeFinder.findRoute(graph, normalizedOrigin, normalizedDestination)
            .orElseThrow(() -> new RouteNotFoundException(
                NO_ROUTE_TEMPLATE.formatted(normalizedOrigin, normalizedDestination)));

        log.debug(ROUTE_FOUND_LOG_TEMPLATE, normalizedOrigin, normalizedDestination, route.route().size());
        return route.route();
    }

    private static String normalizeCountryCode(String rawCode) {
        if (rawCode == null) {
            throw new InvalidCountryCodeException(NULL_COUNTRY_CODE_MESSAGE);
        }

        String normalized = CountryCode.normalize(rawCode);
        if (normalized == null || !RoutingConstants.COUNTRY_CODE_PATTERN.matcher(normalized).matches()) {
            throw new InvalidCountryCodeException(INVALID_COUNTRY_CODE_TEMPLATE.formatted(rawCode));
        }

        return normalized;
    }
}
