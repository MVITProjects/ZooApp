package com.zoo.zooapp.continent.domain.exception;

import java.util.UUID;

public class ContinentHasCountriesException extends RuntimeException {

    public ContinentHasCountriesException(UUID id) {
        super("Continent " + id + " still has countries and cannot be deleted");
    }
}
