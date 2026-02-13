package com.interview.routing.domain.route;

import com.interview.routing.domain.model.CountryGraph;
import com.interview.routing.support.TestGraphFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RouteFinderContractTest {

    private RouteFinder routeFinder;

    @BeforeEach
    void setUp() {
        routeFinder = new BidirectionalBreadthFirstRouteFinder();
    }

    @Test
    void returnsShortestRouteForClassicCase() {
        CountryGraph graph = TestGraphFactory.sampleCountryGraph();

        RouteSearchResult result = routeFinder.findRoute(graph, "CZE", "ITA").orElseThrow();

        assertThat(result.route()).isEqualTo(List.of("CZE", "AUT", "ITA"));
        assertThat(result.exploredNodes()).isGreaterThan(0);
    }

    @Test
    void returnsSingleNodeWhenOriginEqualsDestination() {
        CountryGraph graph = TestGraphFactory.sampleCountryGraph();

        RouteSearchResult result = routeFinder.findRoute(graph, "DEU", "DEU").orElseThrow();

        assertThat(result.route()).isEqualTo(List.of("DEU"));
    }

    @Test
    void returnsEmptyWhenNoLandRoute() {
        CountryGraph graph = TestGraphFactory.sampleCountryGraph();

        assertThat(routeFinder.findRoute(graph, "ISL", "ITA")).isEmpty();
    }

    @Test
    void returnsEmptyWhenCountryDoesNotExist() {
        CountryGraph graph = TestGraphFactory.sampleCountryGraph();

        assertThat(routeFinder.findRoute(graph, "ZZZ", "ITA")).isEmpty();
    }
}
