package com.zooapp.todo.domain.exception;

public class InvalidTodoNameException extends RuntimeException {

    public InvalidTodoNameException(String message) {
        super(message);
    }
}
