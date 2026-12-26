package com.zooapp.todo.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.zooapp.todo.application.command.CreateTodoCommand;
import com.zooapp.todo.application.command.DeleteTodoCommand;
import com.zooapp.todo.application.command.UpdateTodoCommand;
import com.zooapp.todo.application.port.out.TodoRepositoryPort;
import com.zooapp.todo.application.query.GetTodoQuery;
import com.zooapp.todo.application.query.ListTodosQuery;
import com.zooapp.todo.domain.exception.InvalidTodoNameException;
import com.zooapp.todo.domain.exception.TodoNotFoundException;
import com.zooapp.todo.domain.model.Todo;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TodoServiceTest {

    private final List<Todo> store = new ArrayList<>();
    private TodoService service;

    @BeforeEach
    void setUp() {
        TodoRepositoryPort fake = new TodoRepositoryPort() {
            @Override
            public Todo save(Todo todo) {
                Todo saved = Todo.reconstitute(
                        todo.getId() != null ? todo.getId() : UUID.randomUUID(),
                        todo.getName(),
                        todo.isDone(),
                        Instant.now(),
                        Instant.now(),
                        todo.getDeletedAt());
                store.removeIf(t -> t.getId().equals(saved.getId()));
                store.add(saved);
                return saved;
            }

            @Override
            public Optional<Todo> findActiveById(UUID id) {
                return store.stream()
                        .filter(t -> t.getId().equals(id) && !t.isDeleted())
                        .findFirst();
            }

            @Override
            public List<Todo> findAllActive() {
                return store.stream().filter(t -> !t.isDeleted()).toList();
            }
        };
        service = new TodoService(fake);
    }

    @Test
    void createGetAndList() {
        Todo created = service.create(new CreateTodoCommand("Buy food"));
        assertFalse(created.isDone());
        assertEquals(
                created.getId(), service.get(new GetTodoQuery(created.getId())).getId());
        assertEquals(1, service.list(new ListTodosQuery()).size());
    }

    @Test
    void createRejectsBlankName() {
        assertThrows(InvalidTodoNameException.class, () -> service.create(new CreateTodoCommand(" ")));
    }

    @Test
    void getUnknownThrowsNotFound() {
        assertThrows(TodoNotFoundException.class, () -> service.get(new GetTodoQuery(UUID.randomUUID())));
    }

    @Test
    void updateRenamesAndMarksDone() {
        Todo created = service.create(new CreateTodoCommand("a"));
        Todo updated = service.update(new UpdateTodoCommand(created.getId(), "b", true));
        assertEquals("b", updated.getName());
        assertTrue(updated.isDone());
    }

    @Test
    void updateUnknownOrInvalid() {
        assertThrows(
                TodoNotFoundException.class, () -> service.update(new UpdateTodoCommand(UUID.randomUUID(), "b", true)));
        Todo created = service.create(new CreateTodoCommand("a"));
        assertThrows(
                InvalidTodoNameException.class,
                () -> service.update(new UpdateTodoCommand(created.getId(), " ", true)));
    }

    @Test
    void deleteHidesTodoAndSecondDeleteFails() {
        Todo created = service.create(new CreateTodoCommand("a"));
        service.delete(new DeleteTodoCommand(created.getId()));
        assertTrue(service.list(new ListTodosQuery()).isEmpty());
        assertThrows(TodoNotFoundException.class, () -> service.get(new GetTodoQuery(created.getId())));
        assertThrows(TodoNotFoundException.class, () -> service.delete(new DeleteTodoCommand(created.getId())));
    }
}
