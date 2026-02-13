package com.interview.routing.domain.model;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CountryGraphTest {

    @Test
    void normalizesKeysAndValuesToUpperCase() {
        CountryGraph graph = CountryGraph.of(Map.of("cze", List.of("aut")));

        assertThat(graph.containsCountry("CZE")).isTrue();
        assertThat(graph.neighborsOf("CZE")).containsExactly("AUT");
    }

    @Test
    void rejectsNullKey() {
        Map<String, Set<String>> adjacency = new HashMap<>();
        adjacency.put(null, Set.of());

        assertThatThrownBy(() -> new CountryGraph(adjacency))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("null or blank");
    }

    @Test
    void rejectsBlankKey() {
        assertThatThrownBy(() -> CountryGraph.of(Map.of("  ", List.of())))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("null or blank");
    }

    @Test
    void filtersNullBorderValues() {
        Map<String, List<String>> raw = new HashMap<>();
        raw.put("CZE", new java.util.ArrayList<>());
        raw.get("CZE").add("AUT");
        raw.get("CZE").add(null);
        raw.put("AUT", List.of());

        CountryGraph graph = CountryGraph.of(raw);

        assertThat(graph.neighborsOf("CZE")).containsExactly("AUT");
    }

    @Test
    void ofHandlesNullCollectionValue() {
        Map<String, List<String>> raw = new HashMap<>();
        raw.put("CZE", null);

        CountryGraph graph = CountryGraph.of(raw);

        assertThat(graph.containsCountry("CZE")).isTrue();
        assertThat(graph.neighborsOf("CZE")).isEmpty();
    }

    @Test
    void containsCountryReturnsFalseForUnknown() {
        CountryGraph graph = CountryGraph.of(Map.of("CZE", List.of()));

        assertThat(graph.containsCountry("ZZZ")).isFalse();
    }

    @Test
    void neighborsOfReturnsEmptyForUnknown() {
        CountryGraph graph = CountryGraph.of(Map.of("CZE", List.of()));

        assertThat(graph.neighborsOf("ZZZ")).isEmpty();
    }

    @Test
    void sizeReturnsCountryCount() {
        CountryGraph graph = CountryGraph.of(Map.of("CZE", List.of(), "AUT", List.of()));

        assertThat(graph.size()).isEqualTo(2);
    }

    @Test
    void adjacencyIsImmutable() {
        CountryGraph graph = CountryGraph.of(Map.of("CZE", List.of("AUT"), "AUT", List.of()));

        assertThatThrownBy(() -> graph.adjacency().put("NEW", Set.of()))
            .isInstanceOf(UnsupportedOperationException.class);

        assertThatThrownBy(() -> graph.neighborsOf("CZE").add("NEW"))
            .isInstanceOf(UnsupportedOperationException.class);
    }
}
