package com.interview.routing.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.interview.routing.config.RoutingProperties;
import com.interview.routing.domain.exception.CountryDataUnavailableException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CountriesHttpClientTest {

    private static final String DATASET_URL = "https://example.com/countries.json";

    private MockRestServiceServer mockServer;
    private CountriesHttpClient client;

    @BeforeEach
    void setUp() {
        RoutingProperties properties = new RoutingProperties();
        properties.setUrl(DATASET_URL);

        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        RestClient restClient = builder.build();

        client = new CountriesHttpClient(builder, properties, new ObjectMapper());
        ReflectionTestUtils.setField(client, "restClient", restClient);
    }

    @AfterEach
    void tearDown() {
        mockServer.verify();
    }

    @Test
    void parsesValidResponse() {
        String json = """
            [{"cca3":"CZE","borders":["AUT"]},{"cca3":"AUT","borders":[]}]
            """;

        mockServer.expect(requestTo(DATASET_URL))
            .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        List<CountrySnapshot> result = client.fetchCountries();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).cca3()).isEqualTo("CZE");
        assertThat(result.get(0).borders()).containsExactly("AUT");
    }

    @Test
    void throwsOnEmptyBody() {
        mockServer.expect(requestTo(DATASET_URL))
            .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.fetchCountries())
            .isInstanceOf(CountryDataUnavailableException.class)
            .hasMessageContaining("empty");
    }

    @Test
    void throwsOnEmptyArray() {
        mockServer.expect(requestTo(DATASET_URL))
            .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.fetchCountries())
            .isInstanceOf(CountryDataUnavailableException.class)
            .hasMessageContaining("empty");
    }

    @Test
    void throwsOnMalformedJson() {
        mockServer.expect(requestTo(DATASET_URL))
            .andRespond(withSuccess("{not json", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.fetchCountries())
            .isInstanceOf(CountryDataUnavailableException.class)
            .hasMessageContaining("parse");
    }

    @Test
    void throwsOnServerError() {
        mockServer.expect(requestTo(DATASET_URL))
            .andRespond(withServerError());

        assertThatThrownBy(() -> client.fetchCountries())
            .isInstanceOf(CountryDataUnavailableException.class)
            .hasMessageContaining("fetch");
    }

    @Test
    void doesNotRewrapCountryDataUnavailableException() {
        mockServer.expect(requestTo(DATASET_URL))
            .andRespond(withSuccess("  ", MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> client.fetchCountries())
            .isInstanceOf(CountryDataUnavailableException.class)
            .hasMessageContaining("empty")
            .hasNoCause();
    }
}
