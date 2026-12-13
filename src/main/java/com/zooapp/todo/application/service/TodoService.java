package com.zooapp.todo.application.service;

import com.zooapp.todo.application.command.CreateTodoCommand;
import com.zooapp.todo.application.command.DeleteTodoCommand;
import com.zooapp.todo.application.command.UpdateTodoCommand;
import com.zooapp.todo.application.port.in.CreateTodoUseCase;
import com.zooapp.todo.application.port.in.DeleteTodoUseCase;
import com.zooapp.todo.application.port.in.GetTodoUseCase;
import com.zooapp.todo.application.port.in.ListTodosUseCase;
import com.zooapp.todo.application.port.in.UpdateTodoUseCase;
import com.zooapp.todo.application.port.out.TodoRepositoryPort;
import com.zooapp.todo.application.query.GetTodoQuery;
import com.zooapp.todo.application.query.ListTodosQuery;
import com.zooapp.todo.domain.exception.TodoNotFoundException;
import com.zooapp.todo.domain.model.Todo;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class TodoService implements CreateTodoUseCase, GetTodoUseCase, ListTodosUseCase, UpdateTodoUseCase,
        DeleteTodoUseCase {

    private final TodoRepositoryPort todoRepository;

    @Override
    public Todo create(CreateTodoCommand command) {
        return todoRepository.save(Todo.create(command.name()));
    }

    @Override
    @Transactional(readOnly = true)
    public Todo get(GetTodoQuery query) {
        return findActive(query.id());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Todo> list(ListTodosQuery query) {
        return todoRepository.findAllActive();
    }

    @Override
    public Todo update(UpdateTodoCommand command) {
        Todo todo = findActive(command.id());
        todo.rename(command.name());
        if (command.done()) {
            todo.markDone();
        } else {
            todo.markUndone();
        }
        return todoRepository.save(todo);
    }

    @Override
    public void delete(DeleteTodoCommand command) {
        Todo todo = findActive(command.id());
        todo.delete(Instant.now());
        todoRepository.save(todo);
    }

    private Todo findActive(UUID id) {
        return todoRepository.findActiveById(id).orElseThrow(() -> new TodoNotFoundException(id));
    }
}
