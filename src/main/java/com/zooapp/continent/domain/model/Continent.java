package com.zooapp.continent.domain.model;

import com.zooapp.continent.domain.exception.InvalidContinentException;
import java.time.Instant;
import java.util.UUID;

public class Continent {

    public static final int MAX_NAME_LENGTH = 20;

    private final UUID id;
    private String name;
    private final Instant createdAt;
    private final Instant updatedAt;
    private Instant deletedAt;

    private Continent(UUID id, String name, Instant createdAt, Instant updatedAt, Instant deletedAt) {
        this.id = id;
        this.name = normalize(name);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public static Continent create(String name) {
        return new Continent(null, name, null, null, null);
    }

    public static Continent restore(UUID id, String name, Instant createdAt, Instant updatedAt, Instant deletedAt) {
        return new Continent(id, name, createdAt, updatedAt, deletedAt);
    }

    public static String normalize(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidContinentException("Continent name must not be blank");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new InvalidContinentException("Continent name must be at most " + MAX_NAME_LENGTH + " characters");
        }
        return trimmed;
    }

    public void rename(String newName) {
        this.name = normalize(newName);
    }

    public void markDeleted() {
        if (deletedAt == null) {
            this.deletedAt = Instant.now();
        }
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }
}
