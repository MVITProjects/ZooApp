package com.zoo.zooapp.continent.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import com.zoo.zooapp.continent.domain.exception.InvalidContinentException;
import org.junit.jupiter.api.Test;

class ContinentTest {

    @Test
    void createTrimsNameAndAssignsId() {
        Continent c = Continent.create("  Africa ");
        assertEquals("Africa", c.getName());
        assertNotNull(c.getId());
    }

    @Test
    void rejectsNullBlankAndWhitespace() {
        assertThrows(InvalidContinentException.class, () -> Continent.create(null));
        assertThrows(InvalidContinentException.class, () -> Continent.create(""));
        assertThrows(InvalidContinentException.class, () -> Continent.create("   "));
    }

    @Test
    void rejectsNamesOverTwentyCharacters() {
        assertThrows(InvalidContinentException.class, () -> Continent.create("x".repeat(21)));
        assertEquals(20, Continent.create("x".repeat(20)).getName().length());
    }

    @Test
    void renameKeepsIdAndValidates() {
        Continent c = Continent.create("Asia");
        var id = c.getId();
        c.rename(" Europe ");
        assertEquals("Europe", c.getName());
        assertEquals(id, c.getId());
        assertThrows(InvalidContinentException.class, () -> c.rename(" "));
        assertEquals("Europe", c.getName());
    }
}
