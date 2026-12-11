package com.zooapp.continent.infrastructure.adapter.out.persistence.adapter;

import static org.junit.jupiter.api.Assertions.*;

import com.zooapp.continent.domain.model.Continent;
import com.zooapp.continent.domain.valueobject.ContinentName;
import com.zooapp.continent.infrastructure.adapter.out.persistence.mapper.ContinentPersistenceMapper;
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
    void savesWithAuditTimestampsAndUpdates() throws Exception {
        Continent saved = adapter.save(Continent.create(ContinentName.of("Africa")));
        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertEquals(saved.getCreatedAt(), saved.getUpdatedAt());

        Thread.sleep(5);
        saved.rename(ContinentName.of("Afrika"));
        Continent updated = adapter.save(saved);
        assertEquals("Afrika", updated.getName());
        assertEquals(saved.getCreatedAt(), updated.getCreatedAt());
        assertTrue(updated.getUpdatedAt().isAfter(updated.getCreatedAt()));
    }

    @Test
    void softDeletedExcludedAndNameCheckIgnoresCaseAndRemoved() {
        Continent a = adapter.save(Continent.create(ContinentName.of("Africa")));
        adapter.save(Continent.create(ContinentName.of("Asia")));
        assertTrue(adapter.existsActiveByNameIgnoreCase("AFRICA", null));
        assertFalse(adapter.existsActiveByNameIgnoreCase("AFRICA", a.getId()));

        a.markDeleted();
        adapter.save(a);
        assertTrue(adapter.findActiveById(a.getId()).isEmpty());
        assertFalse(adapter.existsActiveByNameIgnoreCase("Africa", null));
        assertEquals(1, adapter.findAllActiveOrderByName().size());
    }
}
