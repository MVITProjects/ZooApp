package com.zooapp.todo.application.port.in;

import com.zooapp.todo.application.command.UpdateTodoCommand;
import com.zooapp.todo.domain.model.Todo;

public interface UpdateTodoUseCase {

    Todo update(UpdateTodoCommand command);
}
