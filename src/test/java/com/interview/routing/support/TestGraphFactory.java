package com.interview.routing.support;

import com.interview.routing.domain.model.CountryGraph;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class TestGraphFactory {

    private TestGraphFactory() {
    }

    public static CountryGraph sampleCountryGraph() {
        Map<String, Set<String>> adjacency = new HashMap<>();
        connect(adjacency, "CZE", "AUT");
        connect(adjacency, "AUT", "ITA");
        connect(adjacency, "CZE", "DEU");
        connect(adjacency, "DEU", "CHE");
        connect(adjacency, "CHE", "ITA");
        connect(adjacency, "ESP", "FRA");
        connect(adjacency, "FRA", "DEU");
        adjacency.putIfAbsent("ISL", new HashSet<>());
        return CountryGraph.of(adjacency);
    }

    private static void connect(Map<String, Set<String>> adjacency, String a, String b) {
        adjacency.computeIfAbsent(a, key -> new HashSet<>()).add(b);
        adjacency.computeIfAbsent(b, key -> new HashSet<>()).add(a);
    }
}
