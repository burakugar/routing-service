package com.interview.routing.domain.model;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public record CountryGraph(Map<String, Set<String>> adjacency) {

    private static final String ADJACENCY_NULL_MESSAGE = "adjacency cannot be null";
    private static final String RAW_ADJACENCY_NULL_MESSAGE = "rawAdjacency cannot be null";
    private static final String COUNTRY_CODE_NULL_OR_BLANK_MESSAGE = "country code cannot be null or blank";

    public CountryGraph {
        Objects.requireNonNull(adjacency, ADJACENCY_NULL_MESSAGE);

        TreeMap<String, Set<String>> normalized = new TreeMap<>();
        adjacency.forEach((countryCode, borders) -> {
            String normalizedCode = CountryCode.normalize(countryCode);
            if (normalizedCode == null) {
                throw new IllegalArgumentException(COUNTRY_CODE_NULL_OR_BLANK_MESSAGE);
            }
            TreeSet<String> normalizedBorders = new TreeSet<>();
            if (borders != null) {
                borders.stream()
                    .filter(Objects::nonNull)
                    .map(CountryCode::normalize)
                    .filter(Objects::nonNull)
                    .forEach(normalizedBorders::add);
            }
            normalized.put(normalizedCode, Collections.unmodifiableSet(normalizedBorders));
        });

        adjacency = Collections.unmodifiableMap(normalized);
    }

    public static CountryGraph of(Map<String, ? extends Collection<String>> rawAdjacency) {
        Objects.requireNonNull(rawAdjacency, RAW_ADJACENCY_NULL_MESSAGE);
        Map<String, Set<String>> map = new HashMap<>(rawAdjacency.size());
        rawAdjacency.forEach((key, value) -> map.put(key, value == null ? Set.of() : new HashSet<>(value)));
        return new CountryGraph(map);
    }

    public boolean containsCountry(String cca3) {
        return adjacency.containsKey(CountryCode.normalize(cca3));
    }

    public Set<String> neighborsOf(String cca3) {
        return adjacency.getOrDefault(CountryCode.normalize(cca3), Set.of());
    }

    public int size() {
        return adjacency.size();
    }
}
