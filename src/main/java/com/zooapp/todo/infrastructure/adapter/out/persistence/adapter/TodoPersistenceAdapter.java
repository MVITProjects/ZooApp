package com.zooapp.todo.infrastructure.adapter.out.persistence.adapter;

import com.zooapp.todo.application.port.out.TodoRepositoryPort;
import com.zooapp.todo.domain.model.Todo;
import com.zooapp.todo.infrastructure.adapter.out.persistence.mapper.TodoPersistenceMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class TodoPersistenceAdapter implements TodoRepositoryPort {

    private final TodoJpaRepository repository;
    private final TodoPersistenceMapper mapper;

    @Override
    public Todo save(Todo todo) {
        return mapper.toDomain(repository.saveAndFlush(mapper.toEntity(todo)));
    }

    @Override
    public Optional<Todo> findActiveById(UUID id) {
        return repository.findByIdAndDeletedAtIsNull(id).map(mapper::toDomain);
    }

    @Override
    public List<Todo> findAllActive() {
        return repository.findAllByDeletedAtIsNull().stream()
                .map(mapper::toDomain)
                .toList();
    }
}
