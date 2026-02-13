package com.interview.routing.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@Getter
@Setter
@ConfigurationProperties(prefix = RoutingConstants.COUNTRIES_PREFIX)
public class RoutingProperties {

    private boolean enabled = true;

    @NotBlank
    private String url = RoutingConstants.DEFAULT_COUNTRIES_URL;
}
