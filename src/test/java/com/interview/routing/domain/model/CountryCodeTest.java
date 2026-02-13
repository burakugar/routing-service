package com.interview.routing.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CountryCodeTest {

    @Test
    void normalizesToUpperCase() {
        assertThat(CountryCode.normalize("cze")).isEqualTo("CZE");
    }

    @Test
    void trimsWhitespace() {
        assertThat(CountryCode.normalize("  aut  ")).isEqualTo("AUT");
    }

    @Test
    void returnsNullForNull() {
        assertThat(CountryCode.normalize(null)).isNull();
    }

    @Test
    void returnsNullForBlank() {
        assertThat(CountryCode.normalize("   ")).isNull();
    }

    @Test
    void returnsNullForEmpty() {
        assertThat(CountryCode.normalize("")).isNull();
    }

    @Test
    void preservesAlreadyNormalized() {
        assertThat(CountryCode.normalize("DEU")).isEqualTo("DEU");
    }
}
