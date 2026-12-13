package com.zooapp.todo.application.port.in;

import com.zooapp.todo.application.command.DeleteTodoCommand;

public interface DeleteTodoUseCase {

    void delete(DeleteTodoCommand command);
}
