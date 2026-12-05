package com.zoo.zooapp.continent.domain.exception;

public class DuplicateContinentException extends RuntimeException {

    public DuplicateContinentException(String name) {
        super("A continent named '" + name + "' already exists");
    }
}
