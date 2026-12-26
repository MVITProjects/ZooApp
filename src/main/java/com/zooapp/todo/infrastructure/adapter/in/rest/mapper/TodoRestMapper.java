package com.zooapp.todo.infrastructure.adapter.in.rest.mapper;

import com.zooapp.todo.application.command.CreateTodoCommand;
import com.zooapp.todo.application.command.DeleteTodoCommand;
import com.zooapp.todo.application.command.UpdateTodoCommand;
import com.zooapp.todo.application.query.GetTodoQuery;
import com.zooapp.todo.application.query.ListTodosQuery;
import com.zooapp.todo.domain.model.Todo;
import com.zooapp.todo.infrastructure.adapter.in.rest.dto.CreateTodoRequest;
import com.zooapp.todo.infrastructure.adapter.in.rest.dto.TodoResponse;
import com.zooapp.todo.infrastructure.adapter.in.rest.dto.UpdateTodoRequest;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class TodoRestMapper {

    public CreateTodoCommand toCommand(CreateTodoRequest request) {
        return new CreateTodoCommand(request.name());
    }

    public UpdateTodoCommand toCommand(UUID id, UpdateTodoRequest request) {
        return new UpdateTodoCommand(id, request.name(), request.done());
    }

    public DeleteTodoCommand toDeleteCommand(UUID id) {
        return new DeleteTodoCommand(id);
    }

    public GetTodoQuery toGetQuery(UUID id) {
        return new GetTodoQuery(id);
    }

    public ListTodosQuery toListQuery() {
        return new ListTodosQuery();
    }

    public TodoResponse toResponse(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getName(),
                todo.isDone(),
                todo.getCreatedAt(),
                todo.getUpdatedAt(),
                todo.getDeletedAt());
    }
}
