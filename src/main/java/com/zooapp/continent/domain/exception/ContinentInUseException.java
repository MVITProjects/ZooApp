package com.zooapp.continent.domain.exception;

import java.util.UUID;

public class ContinentInUseException extends RuntimeException {
    public ContinentInUseException(UUID id) {
        super("Continent " + id + " is referenced by other records and cannot be deleted");
    }
}
