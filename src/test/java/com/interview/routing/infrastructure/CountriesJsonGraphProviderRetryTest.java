package com.interview.routing.infrastructure;

import com.interview.routing.domain.exception.CountryDataUnavailableException;
import com.interview.routing.domain.model.CountryGraph;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CountriesJsonGraphProviderRetryTest {

    @Test
    void succeedsOnFirstAttempt() {
        CountriesHttpClient httpClient = mock(CountriesHttpClient.class);
        when(httpClient.fetchCountries()).thenReturn(List.of(
            new CountrySnapshot("CZE", List.of())
        ));

        CountriesJsonGraphProvider provider = new CountriesJsonGraphProvider(httpClient);
        provider.refreshGraphWithRetry();

        CountryGraph graph = provider.currentGraph();
        assertThat(graph.containsCountry("CZE")).isTrue();
        verify(httpClient, times(1)).fetchCountries();
    }

    @Test
    void retriesAndSucceedsOnSecondAttempt() {
        CountriesHttpClient httpClient = mock(CountriesHttpClient.class);
        AtomicInteger callCount = new AtomicInteger();
        when(httpClient.fetchCountries()).thenAnswer(invocation -> {
            if (callCount.incrementAndGet() == 1) {
                throw new CountryDataUnavailableException("transient failure");
            }
            return List.of(new CountrySnapshot("AUT", List.of()));
        });

        CountriesJsonGraphProvider provider = new CountriesJsonGraphProvider(httpClient);
        provider.refreshGraphWithRetry();

        assertThat(provider.currentGraph().containsCountry("AUT")).isTrue();
        verify(httpClient, times(2)).fetchCountries();
    }

    @Test
    void throwsAfterAllRetriesExhausted() {
        CountriesHttpClient httpClient = mock(CountriesHttpClient.class);
        when(httpClient.fetchCountries())
            .thenThrow(new CountryDataUnavailableException("persistent failure"));

        CountriesJsonGraphProvider provider = new CountriesJsonGraphProvider(httpClient);

        assertThatThrownBy(provider::refreshGraphWithRetry)
            .isInstanceOf(CountryDataUnavailableException.class)
            .hasMessageContaining("persistent failure");

        verify(httpClient, times(3)).fetchCountries();
    }

    @Test
    void currentGraphThrowsWhenNotInitialized() {
        CountriesHttpClient httpClient = mock(CountriesHttpClient.class);
        CountriesJsonGraphProvider provider = new CountriesJsonGraphProvider(httpClient);

        assertThatThrownBy(provider::currentGraph)
            .isInstanceOf(CountryDataUnavailableException.class)
            .hasMessageContaining("not initialized");
    }
}
