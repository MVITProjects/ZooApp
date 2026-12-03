package com.zoo.zooapp.continent.domain.exception;

import java.util.UUID;

public class ContinentNotFoundException extends RuntimeException {

    private final UUID continentId;

    public ContinentNotFoundException(UUID continentId) {
        super("Continent not found with id: " + continentId);
        this.continentId = continentId;
    }

    public UUID getContinentId() {
        return continentId;
    }
}
