package com.interview.routing.infrastructure;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.routing.config.RoutingConstants;
import com.interview.routing.config.RoutingProperties;
import com.interview.routing.domain.exception.CountryDataUnavailableException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.List;

@Component
@ConditionalOnProperty(
    name = RoutingConstants.COUNTRIES_ENABLED_PROPERTY,
    havingValue = RoutingConstants.TRUE_VALUE,
    matchIfMissing = true
)
@RequiredArgsConstructor
@Slf4j
public class CountriesHttpClient {

    private static final TypeReference<List<CountrySnapshot>> COUNTRY_LIST_TYPE = new TypeReference<>() {
    };
    private static final String DATASET_EMPTY_MESSAGE = "Country dataset is empty";
    private static final String PARSE_DATASET_ERROR_MESSAGE = "Failed to parse country dataset";
    private static final String FETCH_DATASET_ERROR_MESSAGE = "Failed to fetch country dataset";
    private static final String UNEXPECTED_PARSE_ERROR_MESSAGE = "Unexpected error while parsing country dataset";
    private static final String INITIALIZED_LOG_TEMPLATE = "CountriesHttpClient initialized for dataset URL {}";
    private static final String FETCHING_DATASET_LOG_TEMPLATE = "Fetching countries dataset from {}";
    private static final String DATASET_FETCHED_LOG_TEMPLATE = "Fetched {} countries from dataset";
    private static final String FETCH_DATASET_FROM_URL_LOG_TEMPLATE = "Failed to fetch country dataset from {}";

    private final RestClient.Builder restClientBuilder;
    private final RoutingProperties routingProperties;
    private final ObjectMapper objectMapper;
    private RestClient restClient;

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(15);

    @PostConstruct
    void initialize() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(CONNECT_TIMEOUT);
        requestFactory.setReadTimeout(READ_TIMEOUT);
        this.restClient = restClientBuilder.requestFactory(requestFactory).build();
        log.info(INITIALIZED_LOG_TEMPLATE, routingProperties.getUrl());
    }

    public List<CountrySnapshot> fetchCountries() {
        try {
            log.debug(FETCHING_DATASET_LOG_TEMPLATE, routingProperties.getUrl());
            String body = restClient.get()
                .uri(routingProperties.getUrl())
                .retrieve()
                .body(String.class);

            if (body == null || body.isBlank()) {
                throw new CountryDataUnavailableException(DATASET_EMPTY_MESSAGE);
            }

            List<CountrySnapshot> response = objectMapper.readValue(body, COUNTRY_LIST_TYPE);

            if (response == null || response.isEmpty()) {
                throw new CountryDataUnavailableException(DATASET_EMPTY_MESSAGE);
            }

            log.info(DATASET_FETCHED_LOG_TEMPLATE, response.size());
            return response;
        } catch (CountryDataUnavailableException e) {
            throw e;
        } catch (JsonProcessingException e) {
            log.error(PARSE_DATASET_ERROR_MESSAGE, e);
            throw new CountryDataUnavailableException(PARSE_DATASET_ERROR_MESSAGE, e);
        } catch (RestClientException e) {
            log.error(FETCH_DATASET_FROM_URL_LOG_TEMPLATE, routingProperties.getUrl(), e);
            throw new CountryDataUnavailableException(FETCH_DATASET_ERROR_MESSAGE, e);
        } catch (RuntimeException e) {
            log.error(UNEXPECTED_PARSE_ERROR_MESSAGE, e);
            throw new CountryDataUnavailableException(PARSE_DATASET_ERROR_MESSAGE, e);
        }
    }
}
