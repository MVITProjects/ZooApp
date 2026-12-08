package com.zooapp.continent.domain.model;

import com.zooapp.continent.domain.exception.InvalidContinentException;
import java.time.Instant;
import java.util.UUID;

/** Continent aggregate. Immutable; invariants enforced on creation and rename. */
public final class Continent {

    public static final int MAX_NAME_LENGTH = 20;

    private final UUID id;
    private final String name;
    private final Instant createdAt;
    private final Instant updatedAt;

    private Continent(UUID id, String name, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Creates a brand-new continent (audit timestamps are assigned by persistence). */
    public static Continent create(String name) {
        return new Continent(UUID.randomUUID(), normalize(name), null, null);
    }

    /** Rebuilds a continent from stored state. */
    public static Continent restore(UUID id, String name, Instant createdAt, Instant updatedAt) {
        return new Continent(id, name, createdAt, updatedAt);
    }

    public Continent rename(String newName) {
        return new Continent(id, normalize(newName), createdAt, updatedAt);
    }

    public static String normalize(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidContinentException("Continent name must not be blank");
        }
        String trimmed = name.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new InvalidContinentException(
                    "Continent name must be at most " + MAX_NAME_LENGTH + " characters");
        }
        return trimmed;
    }

    public UUID id() { return id; }
    public String name() { return name; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
}
