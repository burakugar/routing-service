package com.interview.routing.infrastructure;

import com.interview.routing.domain.model.CountryGraph;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CountriesJsonGraphProviderTest {

    @Test
    void buildsUndirectedGraphFromSnapshots() {
        List<CountrySnapshot> snapshots = List.of(
            new CountrySnapshot("CZE", List.of("AUT")),
            new CountrySnapshot("AUT", List.of()),
            new CountrySnapshot("ITA", List.of("AUT")),
            new CountrySnapshot("BAD1", List.of("AUT"))
        );

        CountryGraph graph = CountriesJsonGraphProvider.buildUndirectedGraph(snapshots);

        assertThat(graph.containsCountry("CZE")).isTrue();
        assertThat(graph.containsCountry("AUT")).isTrue();
        assertThat(graph.containsCountry("ITA")).isTrue();
        assertThat(graph.containsCountry("BAD1")).isFalse();

        assertThat(graph.neighborsOf("AUT")).contains("CZE", "ITA");
        assertThat(graph.neighborsOf("CZE")).contains("AUT");
    }

    @Test
    void handlesNullCca3() {
        List<CountrySnapshot> snapshots = new ArrayList<>();
        snapshots.add(new CountrySnapshot(null, List.of()));
        snapshots.add(new CountrySnapshot("AUT", List.of()));

        CountryGraph graph = CountriesJsonGraphProvider.buildUndirectedGraph(snapshots);

        assertThat(graph.containsCountry("AUT")).isTrue();
        assertThat(graph.size()).isEqualTo(1);
    }

    @Test
    void handlesNullBordersList() {
        List<CountrySnapshot> snapshots = List.of(
            new CountrySnapshot("CZE", null),
            new CountrySnapshot("AUT", List.of())
        );

        CountryGraph graph = CountriesJsonGraphProvider.buildUndirectedGraph(snapshots);

        assertThat(graph.neighborsOf("CZE")).isEmpty();
    }

    @Test
    void handlesEmptyInput() {
        CountryGraph graph = CountriesJsonGraphProvider.buildUndirectedGraph(List.of());

        assertThat(graph.size()).isEqualTo(0);
    }

    @Test
    void ignoresBorderReferencesToInvalidCodes() {
        List<CountrySnapshot> snapshots = List.of(
            new CountrySnapshot("CZE", List.of("INVALID", "AUT")),
            new CountrySnapshot("AUT", List.of())
        );

        CountryGraph graph = CountriesJsonGraphProvider.buildUndirectedGraph(snapshots);

        assertThat(graph.neighborsOf("CZE")).containsExactly("AUT");
    }
}
