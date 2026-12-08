package com.zooapp.continent.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import com.zooapp.continent.domain.exception.InvalidContinentException;
import org.junit.jupiter.api.Test;

class ContinentTest {

    @Test
    void createTrimsName() {
        Continent c = Continent.create("  Africa ");
        assertEquals("Africa", c.name());
        assertNotNull(c.id());
    }

    @Test
    void rejectsBlankAndNull() {
        assertThrows(InvalidContinentException.class, () -> Continent.create(" "));
        assertThrows(InvalidContinentException.class, () -> Continent.create(null));
    }

    @Test
    void lengthBoundary() {
        assertDoesNotThrow(() -> Continent.create("a".repeat(20)));
        assertThrows(InvalidContinentException.class, () -> Continent.create("a".repeat(21)));
    }

    @Test
    void renameKeepsIdAndValidates() {
        Continent c = Continent.create("Asia");
        Continent r = c.rename(" Europe ");
        assertEquals(c.id(), r.id());
        assertEquals("Europe", r.name());
        assertThrows(InvalidContinentException.class, () -> c.rename(""));
    }
}
