package com.interview.routing.domain.port;

import com.interview.routing.domain.model.CountryGraph;

public interface CountryGraphProvider {

    CountryGraph currentGraph();
}
