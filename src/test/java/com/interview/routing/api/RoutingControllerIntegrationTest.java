package com.interview.routing.api;

import com.interview.routing.domain.model.CountryGraph;
import com.interview.routing.domain.port.CountryGraphProvider;
import com.interview.routing.support.TestGraphFactory;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "routing.countries.enabled=false")
@AutoConfigureMockMvc
class RoutingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsValidRoute() throws Exception {
        mockMvc.perform(get("/routing/CZE/ITA"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.route[0]").value("CZE"))
            .andExpect(jsonPath("$.route[1]").value("AUT"))
            .andExpect(jsonPath("$.route[2]").value("ITA"));
    }

    @Test
    void returnsBadRequestForNoRoute() throws Exception {
        mockMvc.perform(get("/routing/ISL/ITA"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("No land route found")));
    }

    @Test
    void returnsBadRequestForInvalidCode() throws Exception {
        mockMvc.perform(get("/routing/CZ/ITA"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("origin must be a 3-letter country code")));
    }

    @Test
    void returnsBadRequestForUnknownCountry() throws Exception {
        mockMvc.perform(get("/routing/USA/ITA"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Unknown origin country code")));
    }

    @Test
    void returnsSingleElementRouteForSameOriginAndDestination() throws Exception {
        mockMvc.perform(get("/routing/DEU/DEU"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.route.length()").value(1))
            .andExpect(jsonPath("$.route[0]").value("DEU"));
    }

    @Test
    void returnsCacheControlHeader() throws Exception {
        mockMvc.perform(get("/routing/CZE/ITA"))
            .andExpect(status().isOk())
            .andExpect(header().exists("Cache-Control"));
    }

    @TestConfiguration
    static class TestConfig {

        @Bean
        @Primary
        CountryGraphProvider testCountryGraphProvider() {
            CountryGraph graph = TestGraphFactory.sampleCountryGraph();
            return () -> graph;
        }
    }
}
