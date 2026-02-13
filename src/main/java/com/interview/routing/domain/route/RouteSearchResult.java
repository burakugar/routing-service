package com.interview.routing.domain.route;

import java.util.List;
import java.util.Objects;

public record RouteSearchResult(List<String> route, int exploredNodes) {

    private static final String ROUTE_NULL_MESSAGE = "route cannot be null";
    private static final String ROUTE_EMPTY_MESSAGE = "route cannot be empty";
    private static final String NEGATIVE_EXPLORED_NODES_MESSAGE = "exploredNodes cannot be negative";

    public RouteSearchResult {
        Objects.requireNonNull(route, ROUTE_NULL_MESSAGE);
        route = List.copyOf(route);
        if (route.isEmpty()) {
            throw new IllegalArgumentException(ROUTE_EMPTY_MESSAGE);
        }
        if (exploredNodes < 0) {
            throw new IllegalArgumentException(NEGATIVE_EXPLORED_NODES_MESSAGE);
        }
    }
}
