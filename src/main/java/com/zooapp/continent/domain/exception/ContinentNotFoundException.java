package com.zooapp.continent.domain.exception;

import java.util.UUID;

public class ContinentNotFoundException extends RuntimeException {
    public ContinentNotFoundException(UUID id) {
        super("Continent " + id + " not found");
    }
}
