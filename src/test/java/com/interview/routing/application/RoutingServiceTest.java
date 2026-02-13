package com.interview.routing.application;

import com.interview.routing.domain.exception.InvalidCountryCodeException;
import com.interview.routing.domain.exception.RouteNotFoundException;
import com.interview.routing.domain.model.CountryGraph;
import com.interview.routing.domain.port.CountryGraphProvider;
import com.interview.routing.domain.route.BidirectionalBreadthFirstRouteFinder;
import com.interview.routing.support.TestGraphFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RoutingServiceTest {

    private RoutingService routingService;

    @BeforeEach
    void setUp() {
        CountryGraph graph = TestGraphFactory.sampleCountryGraph();
        CountryGraphProvider provider = () -> graph;
        routingService = new RoutingService(provider, new BidirectionalBreadthFirstRouteFinder());
    }

    @Test
    void findsRouteWithInputNormalization() {
        List<String> route = routingService.findRoute("cze", "ita");

        assertThat(route).isEqualTo(List.of("CZE", "AUT", "ITA"));
    }

    @Test
    void throwsForInvalidFormat() {
        assertThatThrownBy(() -> routingService.findRoute("cz", "ITA"))
            .isInstanceOf(InvalidCountryCodeException.class)
            .hasMessageContaining("Invalid country code format");
    }

    @Test
    void throwsForUnknownCountryCode() {
        assertThatThrownBy(() -> routingService.findRoute("USA", "ITA"))
            .isInstanceOf(InvalidCountryCodeException.class)
            .hasMessageContaining("Unknown origin country code");
    }

    @Test
    void throwsWhenNoRouteExists() {
        assertThatThrownBy(() -> routingService.findRoute("ISL", "ITA"))
            .isInstanceOf(RouteNotFoundException.class)
            .hasMessageContaining("No land route found");
    }

    @Test
    void returnsSingleElementWhenOriginEqualsDestination() {
        List<String> route = routingService.findRoute("DEU", "DEU");

        assertThat(route).isEqualTo(List.of("DEU"));
    }

    @Test
    void throwsForNullOrigin() {
        assertThatThrownBy(() -> routingService.findRoute(null, "ITA"))
            .isInstanceOf(InvalidCountryCodeException.class)
            .hasMessageContaining("null");
    }

    @Test
    void throwsForNullDestination() {
        assertThatThrownBy(() -> routingService.findRoute("CZE", null))
            .isInstanceOf(InvalidCountryCodeException.class)
            .hasMessageContaining("null");
    }

    @Test
    void throwsForUnknownDestinationCountryCode() {
        assertThatThrownBy(() -> routingService.findRoute("CZE", "USA"))
            .isInstanceOf(InvalidCountryCodeException.class)
            .hasMessageContaining("Unknown destination country code");
    }
}
