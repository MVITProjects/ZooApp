package com.zooapp.todo.domain.valueobject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.zooapp.todo.domain.exception.InvalidTodoNameException;
import org.junit.jupiter.api.Test;

class TodoNameTest {

    @Test
    void trimsValue() {
        assertEquals("Buy food", TodoName.of("  Buy food ").value());
    }

    @Test
    void rejectsNullAndBlank() {
        assertThrows(InvalidTodoNameException.class, () -> TodoName.of(null));
        assertThrows(InvalidTodoNameException.class, () -> TodoName.of("   "));
    }

    @Test
    void acceptsMaxLengthAndRejectsLonger() {
        assertEquals(255, TodoName.of("a".repeat(255)).value().length());
        assertThrows(InvalidTodoNameException.class, () -> TodoName.of("a".repeat(256)));
    }
}
