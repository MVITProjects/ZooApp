package com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto;

import java.util.UUID;

public record ContinentResponse(
        UUID id,
        String name
) {
}
