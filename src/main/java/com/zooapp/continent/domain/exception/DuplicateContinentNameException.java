package com.zooapp.continent.domain.exception;

public class DuplicateContinentNameException extends RuntimeException {
    public DuplicateContinentNameException(String name) {
        super("A continent named '" + name + "' already exists");
    }
}
