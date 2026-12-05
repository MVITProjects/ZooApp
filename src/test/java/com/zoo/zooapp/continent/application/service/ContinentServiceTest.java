package com.zoo.zooapp.continent.application.service;

import static org.junit.jupiter.api.Assertions.*;

import com.zoo.zooapp.continent.application.command.CreateContinentCommand;
import com.zoo.zooapp.continent.application.command.DeleteContinentCommand;
import com.zoo.zooapp.continent.application.command.UpdateContinentCommand;
import com.zoo.zooapp.continent.application.query.GetContinentQuery;
import com.zoo.zooapp.continent.application.query.ListContinentsQuery;
import com.zoo.zooapp.continent.domain.exception.*;
import com.zoo.zooapp.continent.domain.model.Continent;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ContinentServiceTest {

    final InMemoryContinentRepository repo = new InMemoryContinentRepository();
    final ContinentService service = new ContinentService(repo);

    Continent seed(String name) { return repo.save(Continent.create(name)); }

    // --- create / get / list (US1)

    @Test
    void createStoresContinent() {
        Continent c = service.create(new CreateContinentCommand(" Africa "));
        assertEquals("Africa", c.getName());
        assertEquals(c, repo.store.get(c.getId()));
    }

    @Test
    void createRejectsDuplicateIgnoringCaseAndSpaces() {
        service.create(new CreateContinentCommand("Africa"));
        assertThrows(DuplicateContinentException.class,
                () -> service.create(new CreateContinentCommand(" africa ")));
        assertEquals(1, repo.store.size());
    }

    @Test
    void createRejectsInvalidName() {
        assertThrows(InvalidContinentException.class, () -> service.create(new CreateContinentCommand(" ")));
    }

    @Test
    void getFoundAndNotFound() {
        Continent c = seed("Asia");
        assertEquals("Asia", service.get(new GetContinentQuery(c.getId())).getName());
        assertThrows(ContinentNotFoundException.class, () -> service.get(new GetContinentQuery(UUID.randomUUID())));
    }

    @Test
    void listEmptyAndNonEmpty() {
        assertTrue(service.list(new ListContinentsQuery()).isEmpty());
        seed("Asia");
        seed("Europe");
        assertEquals(2, service.list(new ListContinentsQuery()).size());
    }

    // --- update (US2)

    @Test
    void renamesKeepingId() {
        Continent c = seed("Asia");
        Continent r = service.update(new UpdateContinentCommand(c.getId(), "Eurasia"));
        assertEquals(c.getId(), r.getId());
        assertEquals("Eurasia", repo.store.get(c.getId()).getName());
    }

    @Test
    void allowsChangingCaseOfOwnName() {
        Continent c = seed("Asia");
        assertEquals("ASIA", service.update(new UpdateContinentCommand(c.getId(), "ASIA")).getName());
    }

    @Test
    void updateRejectsNameOfAnotherContinent() {
        seed("Asia");
        Continent e = seed("Europe");
        assertThrows(DuplicateContinentException.class,
                () -> service.update(new UpdateContinentCommand(e.getId(), "asia")));
    }

    @Test
    void updateNotFoundAndInvalid() {
        assertThrows(ContinentNotFoundException.class,
                () -> service.update(new UpdateContinentCommand(UUID.randomUUID(), "X")));
        Continent c = seed("Asia");
        assertThrows(InvalidContinentException.class,
                () -> service.update(new UpdateContinentCommand(c.getId(), " ")));
    }

    // --- delete (US3)

    @Test
    void deletesEmptyContinent() {
        Continent c = seed("Oceania");
        service.delete(new DeleteContinentCommand(c.getId()));
        assertTrue(repo.store.isEmpty());
    }

    @Test
    void deleteNotFound() {
        assertThrows(ContinentNotFoundException.class, () -> service.delete(new DeleteContinentCommand(UUID.randomUUID())));
    }

    @Test
    void deleteBlockedWhenCountriesExist() {
        Continent c = seed("Europe");
        repo.withCountries.add(c.getId());
        assertThrows(ContinentHasCountriesException.class, () -> service.delete(new DeleteContinentCommand(c.getId())));
        assertTrue(repo.store.containsKey(c.getId()));
    }
}
