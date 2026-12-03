package com.zoo.zooapp.continent.application.port.in;

import java.util.Objects;
import java.util.UUID;

public record GetContinentByIdQuery(UUID id) {

    public GetContinentByIdQuery {
        Objects.requireNonNull(id, "Continent id must not be null");
    }
}
