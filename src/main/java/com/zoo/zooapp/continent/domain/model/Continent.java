package com.zoo.zooapp.continent.domain.model;

import com.zoo.zooapp.continent.domain.exception.InvalidContinentNameException;

import java.util.Objects;
import java.util.UUID;

public final class Continent {

    public static final int MAX_NAME_LENGTH = 20;

    private final UUID id;
    private final String name;

    private Continent(UUID id, String name) {
        if (id == null) {
            throw new IllegalArgumentException("Continent id must not be null");
        }
        this.id = id;
        this.name = normalizeAndValidateName(name);
    }

    public static Continent create(String name) {
        return new Continent(UUID.randomUUID(), name);
    }

    public static Continent reconstitute(UUID id, String name) {
        return new Continent(id, name);
    }

    public Continent rename(String newName) {
        return new Continent(this.id, newName);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    private static String normalizeAndValidateName(String rawName) {
        if (rawName == null) {
            throw new InvalidContinentNameException("Continent name must not be blank");
        }
        String trimmed = rawName.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidContinentNameException("Continent name must not be blank");
        }
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new InvalidContinentNameException(
                    "Continent name must not exceed " + MAX_NAME_LENGTH + " characters");
        }
        return trimmed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Continent other)) {
            return false;
        }
        return Objects.equals(id, other.id) && Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return "Continent{id=" + id + ", name='" + name + "'}";
    }
}
