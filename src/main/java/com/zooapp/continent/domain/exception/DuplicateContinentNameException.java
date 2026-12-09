package com.zooapp.continent.domain.exception;

public class DuplicateContinentNameException extends RuntimeException {

    public DuplicateContinentNameException(String message) {
        super(message);
    }
}
