package com.zooapp.continent.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import com.zooapp.continent.domain.valueobject.ContinentName;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ContinentTest {

    @Test
    void rename() {
        Continent c = Continent.create(ContinentName.of("Asia"));
        c.rename(ContinentName.of(" Europe "));
        assertEquals("Europe", c.getName());
    }

    @Test
    void rejectsNullName() {
        assertThrows(NullPointerException.class, () -> Continent.create(null));
        Continent c = Continent.create(ContinentName.of("Asia"));
        assertThrows(NullPointerException.class, () -> c.rename(null));
    }

    @Test
    void equalsAndHashCodeUseId() {
        UUID id = UUID.randomUUID();
        Continent a = Continent.restore(id, ContinentName.of("Asia"), null, null, null);
        Continent b = Continent.restore(id, ContinentName.of("Europe"), null, null, null);
        Continent other = Continent.restore(UUID.randomUUID(), ContinentName.of("Asia"), null, null, null);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, other);
    }

    @Test
    void unsavedContinentsAreEqualOnlyToThemselves() {
        Continent a = Continent.create(ContinentName.of("Asia"));
        Continent b = Continent.create(ContinentName.of("Asia"));

        assertEquals(a, a);
        assertNotEquals(a, b);
    }

    @Test
    void markDeleted() {
        Continent c = Continent.create(ContinentName.of("Asia"));
        assertFalse(c.isDeleted());
        c.markDeleted();
        assertTrue(c.isDeleted());
        assertNotNull(c.getDeletedAt());
    }
}
