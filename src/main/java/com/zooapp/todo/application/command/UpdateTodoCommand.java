package com.zooapp.todo.application.command;

import java.util.UUID;

public record UpdateTodoCommand(UUID id, String name, boolean done) {
}
