package com.zooapp.todo.application.command;

import java.util.UUID;

public record DeleteTodoCommand(UUID id) {
}
