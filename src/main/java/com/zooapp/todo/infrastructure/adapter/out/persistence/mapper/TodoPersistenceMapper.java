package com.zooapp.todo.infrastructure.adapter.out.persistence.mapper;

import com.zooapp.todo.domain.model.Todo;
import com.zooapp.todo.infrastructure.adapter.out.persistence.entity.TodoEntity;
import org.springframework.stereotype.Component;

@Component
public class TodoPersistenceMapper {

    public Todo toDomain(TodoEntity entity) {
        return Todo.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.isDone(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getDeletedAt());
    }

    public TodoEntity toEntity(Todo todo) {
        TodoEntity entity = new TodoEntity();
        entity.setId(todo.getId());
        entity.setName(todo.getName());
        entity.setDone(todo.isDone());
        entity.setCreatedAt(todo.getCreatedAt());
        entity.setUpdatedAt(todo.getUpdatedAt());
        entity.setDeletedAt(todo.getDeletedAt());
        return entity;
    }
}
