package com.zooapp.continent.domain.valueobject;

import static org.junit.jupiter.api.Assertions.*;

import com.zooapp.continent.domain.exception.InvalidContinentException;
import org.junit.jupiter.api.Test;

class ContinentNameTest {

    @Test
    void trimsValue() {
        assertEquals("Africa", ContinentName.of("  Africa ").value());
    }

    @Test
    void rejectsBlankAndNull() {
        assertThrows(InvalidContinentException.class, () -> ContinentName.of("  "));
        assertThrows(InvalidContinentException.class, () -> ContinentName.of(null));
    }

    @Test
    void enforcesMaxLengthAfterTrim() {
        assertThrows(InvalidContinentException.class, () -> ContinentName.of("x".repeat(21)));
        assertEquals(20, ContinentName.of("  " + "x".repeat(20) + "  ").value().length());
    }

    @Test
    void equalityByValue() {
        assertEquals(ContinentName.of(" Asia "), ContinentName.of("Asia"));
    }
}
