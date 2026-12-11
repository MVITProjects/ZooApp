package com.zooapp.continent.domain.valueobject;

import com.zooapp.continent.domain.exception.InvalidContinentException;

public record ContinentName(String value) {

    public static final int MAX_LENGTH = 20;

    public ContinentName {
        if (value == null || value.isBlank()) {
            throw new InvalidContinentException("Continent name must not be blank");
        }
        value = value.trim();
        if (value.length() > MAX_LENGTH) {
            throw new InvalidContinentException("Continent name must be at most " + MAX_LENGTH + " characters");
        }
    }

    public static ContinentName of(String value) {
        return new ContinentName(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
