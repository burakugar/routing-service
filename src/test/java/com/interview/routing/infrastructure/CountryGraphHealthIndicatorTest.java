package com.interview.routing.infrastructure;

import com.interview.routing.domain.exception.CountryDataUnavailableException;
import com.interview.routing.domain.model.CountryGraph;
import com.interview.routing.domain.port.CountryGraphProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CountryGraphHealthIndicatorTest {

    @Test
    void reportsUpWhenGraphIsLoaded() {
        CountryGraph graph = CountryGraph.of(Map.of("CZE", List.of(), "AUT", List.of()));
        CountryGraphProvider provider = () -> graph;

        Health health = new CountryGraphHealthIndicator(provider).health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails()).containsEntry("countries", 2);
    }

    @Test
    void reportsDownWhenGraphIsNotLoaded() {
        CountryGraphProvider provider = () -> {
            throw new CountryDataUnavailableException("not initialized");
        };

        Health health = new CountryGraphHealthIndicator(provider).health();

        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails()).containsKey("reason");
    }
}
