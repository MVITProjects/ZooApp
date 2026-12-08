package com.zooapp.continent.infrastructure.adapter.out.persistence.adapter;

import static org.junit.jupiter.api.Assertions.*;

import com.zooapp.continent.domain.exception.DuplicateContinentNameException;
import com.zooapp.continent.domain.model.Continent;
import com.zooapp.continent.infrastructure.adapter.out.persistence.mapper.ContinentPersistenceMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import({ContinentPersistenceAdapter.class, ContinentPersistenceMapper.class})
class ContinentPersistenceAdapterTest {

    @Autowired
    ContinentPersistenceAdapter adapter;

    @Test
    void saveSetsAuditTimestampsAndFinds() {
        Continent saved = adapter.save(Continent.create("Africa"));
        assertNotNull(saved.createdAt());
        assertNotNull(saved.updatedAt());
        assertEquals("Africa", adapter.findById(saved.id()).orElseThrow().name());
    }

    @Test
    void updateKeepsCreatedAt() {
        Continent saved = adapter.save(Continent.create("Asya"));
        Continent updated = adapter.save(saved.rename("Asia"));
        assertEquals("Asia", updated.name());
        assertEquals(saved.createdAt(), updated.createdAt());
        assertFalse(updated.updatedAt().isBefore(saved.updatedAt()));
    }

    @Test
    void listIsOrderedIgnoringCase() {
        adapter.save(Continent.create("europe"));
        adapter.save(Continent.create("Asia"));
        adapter.save(Continent.create("Africa"));
        var names = adapter.findAllOrderedByName().stream().map(Continent::name).toList();
        assertEquals(java.util.List.of("Africa", "Asia", "europe"), names);
    }

    @Test
    void existsIgnoresCaseAndExcludesSelf() {
        Continent c = adapter.save(Continent.create("Asia"));
        assertTrue(adapter.existsByNameIgnoreCase("ASIA", null));
        assertTrue(adapter.existsByNameIgnoreCase("asia", UUID.randomUUID()));
        assertFalse(adapter.existsByNameIgnoreCase("asia", c.id()));
    }

    @Test
    void uniqueViolationMapsToDuplicate() {
        adapter.save(Continent.create("Asia"));
        assertThrows(DuplicateContinentNameException.class, () -> adapter.save(Continent.create("Asia")));
    }

    @Test
    void deleteRemoves() {
        Continent c = adapter.save(Continent.create("Asia"));
        adapter.deleteById(c.id());
        assertTrue(adapter.findById(c.id()).isEmpty());
    }
}
