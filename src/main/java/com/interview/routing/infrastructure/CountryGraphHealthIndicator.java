package com.interview.routing.infrastructure;

import com.interview.routing.domain.model.CountryGraph;
import com.interview.routing.domain.port.CountryGraphProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CountryGraphHealthIndicator implements HealthIndicator {

    private final CountryGraphProvider countryGraphProvider;

    @Override
    public Health health() {
        try {
            CountryGraph graph = countryGraphProvider.currentGraph();
            return Health.up()
                .withDetail("countries", graph.size())
                .build();
        } catch (Exception e) {
            return Health.down()
                .withDetail("reason", e.getMessage())
                .build();
        }
    }
}
