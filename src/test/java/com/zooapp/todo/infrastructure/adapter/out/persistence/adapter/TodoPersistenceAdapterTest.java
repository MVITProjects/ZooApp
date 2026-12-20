package com.zooapp.todo.infrastructure.adapter.out.persistence.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.zooapp.todo.domain.model.Todo;
import com.zooapp.todo.infrastructure.adapter.out.persistence.mapper.TodoPersistenceMapper;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.zooapp.support.PostgresContainerConfig;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.context.annotation.Import;

/**
 * Runs against real PostgreSQL (Testcontainers) with the actual Flyway migrations and
 * {@code ddl-auto: validate}, so a drift between entity and migration fails here.
 */
@Testcontainers(disabledWithoutDocker = true)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {"spring.flyway.enabled=true", "spring.jpa.hibernate.ddl-auto=validate"})
@Import({PostgresContainerConfig.class, TodoPersistenceAdapter.class, TodoPersistenceMapper.class})
class TodoPersistenceAdapterTest {

    @Autowired
    private TodoPersistenceAdapter adapter;

    @Test
    void saveSetsIdAndTimestamps() {
        Todo saved = adapter.save(Todo.create("Buy food"));
        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
        assertFalse(saved.isDone());
        assertTrue(adapter.findActiveById(saved.getId()).isPresent());
        assertEquals(1, adapter.findAllActive().size());
    }

    @Test
    void updateKeepsCreatedAtAndRefreshesUpdatedAt() throws Exception {
        Todo saved = adapter.save(Todo.create("a"));
        Thread.sleep(5);
        saved.rename("b");
        saved.markDone();
        Todo updated = adapter.save(saved);
        assertEquals("b", updated.getName());
        assertTrue(updated.isDone());
        assertEquals(saved.getCreatedAt(), updated.getCreatedAt());
        assertTrue(updated.getUpdatedAt().isAfter(saved.getUpdatedAt()));
    }

    @Test
    void deletedTodosAreExcluded() {
        Todo saved = adapter.save(Todo.create("a"));
        saved.delete(Instant.now());
        Todo deleted = adapter.save(saved);
        assertNotNull(deleted.getDeletedAt());
        assertTrue(adapter.findActiveById(saved.getId()).isEmpty());
        assertTrue(adapter.findAllActive().isEmpty());
    }
}
