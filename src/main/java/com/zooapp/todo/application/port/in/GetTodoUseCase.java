package com.zooapp.todo.application.port.in;

import com.zooapp.todo.application.query.GetTodoQuery;
import com.zooapp.todo.domain.model.Todo;

public interface GetTodoUseCase {

    Todo get(GetTodoQuery query);
}
