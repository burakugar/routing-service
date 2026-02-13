package com.interview.routing.domain.route;

import com.interview.routing.domain.model.CountryGraph;

import java.util.Optional;

public interface RouteFinder {

    Optional<RouteSearchResult> findRoute(CountryGraph graph, String origin, String destination);
}
