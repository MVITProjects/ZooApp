package com.zooapp.todo.infrastructure.adapter.in.rest.dto;

import java.time.Instant;
import java.util.UUID;

public record TodoResponse(UUID id, String name, boolean done, Instant createdAt, Instant updatedAt,
                           Instant deletedAt) {
}
