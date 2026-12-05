package com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.adapter;

import static org.junit.jupiter.api.Assertions.*;

import com.zoo.zooapp.continent.domain.model.Continent;
import com.zoo.zooapp.continent.domain.exception.ContinentHasCountriesException;
import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.mapper.ContinentPersistenceMapper;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class ContinentPersistenceAdapterTest {

    @Autowired ContinentJpaRepository continents;
    @Autowired JdbcTemplate jdbc;

    ContinentPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new ContinentPersistenceAdapter(continents, new ContinentPersistenceMapper());
    }

    @Test
    void saveFindAndList() {
        Continent saved = adapter.save(Continent.create("Africa"));
        assertEquals("Africa", adapter.findById(saved.getId()).orElseThrow().getName());
        assertEquals(1, adapter.findAll().size());
        assertTrue(adapter.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void saveExistingUpdatesName() {
        Continent c = adapter.save(Continent.create("Asia"));
        c.rename("Eurasia");
        adapter.save(c);
        assertEquals("Eurasia", adapter.findById(c.getId()).orElseThrow().getName());
        assertEquals(1, adapter.findAll().size());
    }

    @Test
    void existsByNameIgnoreCaseHonoursExcludedId() {
        Continent c = adapter.save(Continent.create("Africa"));
        assertTrue(adapter.existsByNameIgnoreCase("aFRICA", null));
        assertFalse(adapter.existsByNameIgnoreCase("aFRICA", c.getId()));
        assertFalse(adapter.existsByNameIgnoreCase("Asia", null));
    }

    @Test
    void deleteRemovesContinent() {
        Continent c = adapter.save(Continent.create("Oceania"));
        adapter.deleteById(c.getId());
        assertTrue(adapter.findById(c.getId()).isEmpty());
    }

    @Test
    void deleteBlockedByForeignKeyWhenCountriesExist() {
        jdbc.execute("CREATE TABLE country (id_country UUID PRIMARY KEY, "
                + "fk_continent UUID NOT NULL REFERENCES continent(id_continent))");
        Continent c = adapter.save(Continent.create("Europe"));
        jdbc.update("INSERT INTO country (id_country, fk_continent) VALUES (?, ?)", UUID.randomUUID(), c.getId());
        assertThrows(ContinentHasCountriesException.class, () -> adapter.deleteById(c.getId()));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM continent", Integer.class));
    }

    @Test
    void databaseRejectsExactDuplicateName() {
        adapter.save(Continent.create("Africa"));
        DataIntegrityViolationException e = assertThrows(DataIntegrityViolationException.class,
                () -> adapter.save(Continent.create("Africa")));
        assertTrue(e.getMessage().toLowerCase().contains("uq_continent_name"), e.getMessage());
    }
}
