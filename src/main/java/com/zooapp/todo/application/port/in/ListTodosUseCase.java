package com.zooapp.todo.application.port.in;

import com.zooapp.todo.application.query.ListTodosQuery;
import com.zooapp.todo.domain.model.Todo;
import java.util.List;

public interface ListTodosUseCase {

    List<Todo> list(ListTodosQuery query);
}
