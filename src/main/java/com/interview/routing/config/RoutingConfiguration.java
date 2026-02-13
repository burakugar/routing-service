package com.interview.routing.config;

import com.interview.routing.domain.route.BidirectionalBreadthFirstRouteFinder;
import com.interview.routing.domain.route.RouteFinder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(RoutingProperties.class)
@Slf4j
public class RoutingConfiguration {

    private static final String ROUTE_FINDER_STRATEGY = "bidirectional BFS";
    private static final String ROUTE_FINDER_STRATEGY_LOG_TEMPLATE = "Using route finder strategy: {}";

    @Bean
    public RouteFinder routeFinder() {
        // Unweighted graph + single source/target query: bidirectional BFS is the selected strategy.
        log.info(ROUTE_FINDER_STRATEGY_LOG_TEMPLATE, ROUTE_FINDER_STRATEGY);
        return new BidirectionalBreadthFirstRouteFinder();
    }
}
