package com.zooapp.todo.domain.valueobject;

import com.zooapp.todo.domain.exception.InvalidTodoNameException;

public record TodoName(String value) {

    public static final int MAX_LENGTH = 255;

    public TodoName {
        if (value == null || value.isBlank()) {
            throw new InvalidTodoNameException("Todo name must not be blank");
        }
        value = value.trim();
        if (value.length() > MAX_LENGTH) {
            throw new InvalidTodoNameException("Todo name must be at most " + MAX_LENGTH + " characters");
        }
    }

    public static TodoName of(String value) {
        return new TodoName(value);
    }
}
