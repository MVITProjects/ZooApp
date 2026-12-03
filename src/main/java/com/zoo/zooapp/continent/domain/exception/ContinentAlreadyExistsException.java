package com.zoo.zooapp.continent.domain.exception;

public class ContinentAlreadyExistsException extends RuntimeException {

    private final String continentName;

    public ContinentAlreadyExistsException(String continentName) {
        super("Continent already exists with name: " + continentName);
        this.continentName = continentName;
    }

    public String getContinentName() {
        return continentName;
    }
}
