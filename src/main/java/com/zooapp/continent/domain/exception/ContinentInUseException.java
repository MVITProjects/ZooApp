package com.zooapp.continent.domain.exception;

public class ContinentInUseException extends RuntimeException {

    public ContinentInUseException(String message) {
        super(message);
    }
}
