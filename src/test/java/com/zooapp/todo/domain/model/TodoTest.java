package com.zooapp.todo.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.zooapp.todo.domain.exception.InvalidTodoNameException;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class TodoTest {

    @Test
    void createDefaultsToNotDone() {
        Todo todo = Todo.create("Buy food");
        assertEquals("Buy food", todo.getName());
        assertFalse(todo.isDone());
        assertNull(todo.getDeletedAt());
        assertFalse(todo.isDeleted());
    }

    @Test
    void createRejectsBlankName() {
        assertThrows(InvalidTodoNameException.class, () -> Todo.create(" "));
    }

    @Test
    void renameAndToggleDone() {
        Todo todo = Todo.create("a");
        todo.rename("b");
        todo.markDone();
        assertEquals("b", todo.getName());
        assertTrue(todo.isDone());
        todo.markUndone();
        assertFalse(todo.isDone());
    }

    @Test
    void deleteSetsDeletedAt() {
        Todo todo = Todo.create("a");
        todo.delete(Instant.now());
        assertNotNull(todo.getDeletedAt());
        assertTrue(todo.isDeleted());
    }
}
