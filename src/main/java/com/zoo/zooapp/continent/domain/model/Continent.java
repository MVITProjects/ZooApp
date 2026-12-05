package com.zoo.zooapp.continent.domain.model;

import com.zoo.zooapp.continent.domain.exception.InvalidContinentException;
import java.util.Objects;
import java.util.UUID;

public final class Continent {

    public static final int NAME_MAX_LENGTH = 20;

    private final UUID id;
    private String name;

    private Continent(UUID id, String name) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = normalize(name);
    }

    public static Continent create(String name) {
        return new Continent(UUID.randomUUID(), name);
    }

    public static Continent restore(UUID id, String name) {
        return new Continent(id, name);
    }

    public void rename(String newName) {
        this.name = normalize(newName);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    private static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidContinentException("Continent name must not be blank");
        }
        String trimmed = raw.trim();
        if (trimmed.length() > NAME_MAX_LENGTH) {
            throw new InvalidContinentException(
                    "Continent name must be at most " + NAME_MAX_LENGTH + " characters");
        }
        return trimmed;
    }
}
