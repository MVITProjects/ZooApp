package com.zooapp.todo.infrastructure.adapter.in.rest.controller;

import com.zooapp.todo.application.port.in.CreateTodoUseCase;
import com.zooapp.todo.application.port.in.DeleteTodoUseCase;
import com.zooapp.todo.application.port.in.GetTodoUseCase;
import com.zooapp.todo.application.port.in.ListTodosUseCase;
import com.zooapp.todo.application.port.in.UpdateTodoUseCase;
import com.zooapp.todo.infrastructure.adapter.in.rest.dto.CreateTodoRequest;
import com.zooapp.todo.infrastructure.adapter.in.rest.dto.TodoResponse;
import com.zooapp.todo.infrastructure.adapter.in.rest.dto.UpdateTodoRequest;
import com.zooapp.todo.infrastructure.adapter.in.rest.mapper.TodoRestMapper;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/todos")
@Validated
@RequiredArgsConstructor
public class TodoController {

    private final CreateTodoUseCase createTodo;
    private final GetTodoUseCase getTodo;
    private final ListTodosUseCase listTodos;
    private final UpdateTodoUseCase updateTodo;
    private final DeleteTodoUseCase deleteTodo;
    private final TodoRestMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TodoResponse create(@Valid @RequestBody CreateTodoRequest request) {
        return mapper.toResponse(createTodo.create(mapper.toCommand(request)));
    }

    @GetMapping
    public List<TodoResponse> list() {
        return listTodos.list(mapper.toListQuery()).stream()
                .map(mapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public TodoResponse get(@PathVariable UUID id) {
        return mapper.toResponse(getTodo.get(mapper.toGetQuery(id)));
    }

    @PutMapping("/{id}")
    public TodoResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateTodoRequest request) {
        return mapper.toResponse(updateTodo.update(mapper.toCommand(id, request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        deleteTodo.delete(mapper.toDeleteCommand(id));
    }
}
