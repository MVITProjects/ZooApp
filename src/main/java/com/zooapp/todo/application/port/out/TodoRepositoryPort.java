package com.zooapp.todo.application.port.out;

import com.zooapp.todo.domain.model.Todo;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TodoRepositoryPort {

    Todo save(Todo todo);

    Optional<Todo> findActiveById(UUID id);

    List<Todo> findAllActive();
}
