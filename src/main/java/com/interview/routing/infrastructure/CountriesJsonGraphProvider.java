package com.interview.routing.infrastructure;

import com.interview.routing.config.RoutingConstants;
import com.interview.routing.domain.exception.CountryDataUnavailableException;
import com.interview.routing.domain.model.CountryCode;
import com.interview.routing.domain.model.CountryGraph;
import com.interview.routing.domain.port.CountryGraphProvider;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

@Component
@ConditionalOnProperty(
    name = RoutingConstants.COUNTRIES_ENABLED_PROPERTY,
    havingValue = RoutingConstants.TRUE_VALUE,
    matchIfMissing = true
)
@RequiredArgsConstructor
@Slf4j
public class CountriesJsonGraphProvider implements CountryGraphProvider {

    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 2000;

    private final CountriesHttpClient countriesHttpClient;
    private final AtomicReference<CountryGraph> graphRef = new AtomicReference<>();

    @PostConstruct
    void initialize() {
        log.info("Initializing country graph provider");
        refreshGraphWithRetry();
    }

    @Scheduled(fixedDelayString = "${routing.countries.refresh-interval-ms:86400000}")
    void scheduledRefresh() {
        try {
            refreshGraph();
        } catch (CountryDataUnavailableException e) {
            log.warn("Scheduled graph refresh failed, keeping existing graph", e);
        }
    }

    void refreshGraphWithRetry() {
        CountryDataUnavailableException lastFailure = null;

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                refreshGraph();
                return;
            } catch (CountryDataUnavailableException e) {
                lastFailure = e;
                if (attempt < MAX_RETRIES) {
                    long delay = RETRY_DELAY_MS * attempt;
                    log.warn("Failed to load country graph (attempt {}/{}), retrying in {}ms",
                        attempt, MAX_RETRIES, delay, e);
                    try {
                        Thread.sleep(delay);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new CountryDataUnavailableException(
                            "Interrupted while retrying country data load", ie);
                    }
                }
            }
        }

        log.error("Failed to load country graph after {} attempts", MAX_RETRIES, lastFailure);
        throw lastFailure;
    }

    @Override
    public CountryGraph currentGraph() {
        CountryGraph graph = graphRef.get();
        if (graph == null) {
            throw new CountryDataUnavailableException("Country graph is not initialized");
        }
        return graph;
    }

    void refreshGraph() {
        List<CountrySnapshot> countries = countriesHttpClient.fetchCountries();
        CountryGraph graph = buildUndirectedGraph(countries);
        graphRef.set(graph);
        log.info("Country graph loaded with {} countries", graph.size());
    }

    static CountryGraph buildUndirectedGraph(List<CountrySnapshot> countries) {
        Set<String> countryCodes = new HashSet<>();

        for (CountrySnapshot country : countries) {
            String code = CountryCode.normalize(country.cca3());
            if (isValidCode(code)) {
                countryCodes.add(code);
            }
        }

        Map<String, Set<String>> adjacency = new HashMap<>();
        countryCodes.forEach(code -> adjacency.put(code, new HashSet<>()));

        for (CountrySnapshot country : countries) {
            String code = CountryCode.normalize(country.cca3());
            if (!countryCodes.contains(code)) {
                continue;
            }

            List<String> borders = country.borders() == null ? List.of() : country.borders();
            for (String border : borders) {
                String borderCode = CountryCode.normalize(border);
                if (!countryCodes.contains(borderCode)) {
                    continue;
                }

                adjacency.get(code).add(borderCode);
                adjacency.get(borderCode).add(code);
            }
        }

        return CountryGraph.of(adjacency);
    }

    private static boolean isValidCode(String code) {
        return code != null && RoutingConstants.COUNTRY_CODE_PATTERN.matcher(code).matches();
    }
}
