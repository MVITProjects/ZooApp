package com.zooapp.continent.infrastructure.adapter.in.rest.dto;

import java.time.Instant;
import java.util.UUID;

public record ContinentResponse(UUID id, String name, Instant createdAt, Instant updatedAt) {
}
