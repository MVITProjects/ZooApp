package com.zooapp.todo.infrastructure.adapter.out.persistence.adapter;

import com.zooapp.todo.infrastructure.adapter.out.persistence.entity.TodoEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoJpaRepository extends JpaRepository<TodoEntity, UUID> {

    Optional<TodoEntity> findByIdAndDeletedAtIsNull(UUID id);

    List<TodoEntity> findAllByDeletedAtIsNull();
}
