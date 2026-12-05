package com.zoo.zooapp.continent.domain.exception;

import java.util.UUID;

public class ContinentNotFoundException extends RuntimeException {

    public ContinentNotFoundException(UUID id) {
        super("Continent not found: " + id);
    }
}
