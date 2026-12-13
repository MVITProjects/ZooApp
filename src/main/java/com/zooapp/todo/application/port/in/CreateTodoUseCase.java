package com.zooapp.todo.application.port.in;

import com.zooapp.todo.application.command.CreateTodoCommand;
import com.zooapp.todo.domain.model.Todo;

public interface CreateTodoUseCase {

    Todo create(CreateTodoCommand command);
}
