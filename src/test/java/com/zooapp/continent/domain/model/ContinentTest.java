package com.zooapp.continent.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import com.zooapp.continent.domain.exception.InvalidContinentException;
import org.junit.jupiter.api.Test;

class ContinentTest {

    @Test
    void trimsName() {
        assertEquals("Africa", Continent.create("  Africa ").getName());
    }

    @Test
    void rejectsBlankAndNull() {
        assertThrows(InvalidContinentException.class, () -> Continent.create("  "));
        assertThrows(InvalidContinentException.class, () -> Continent.create(null));
    }

    @Test
    void rejectsTooLong() {
        assertThrows(InvalidContinentException.class, () -> Continent.create("x".repeat(21)));
        assertEquals(20, Continent.create("x".repeat(20)).getName().length());
    }

    @Test
    void renameValidates() {
        Continent c = Continent.create("Asia");
        c.rename(" Europe ");
        assertEquals("Europe", c.getName());
        assertThrows(InvalidContinentException.class, () -> c.rename(""));
    }

    @Test
    void markDeleted() {
        Continent c = Continent.create("Asia");
        assertFalse(c.isDeleted());
        c.markDeleted();
        assertTrue(c.isDeleted());
        assertNotNull(c.getDeletedAt());
    }
}
