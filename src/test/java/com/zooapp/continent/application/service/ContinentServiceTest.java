package com.zooapp.continent.application.service;

import static org.junit.jupiter.api.Assertions.*;

import com.zooapp.continent.application.command.CreateContinentCommand;
import com.zooapp.continent.application.command.DeleteContinentCommand;
import com.zooapp.continent.application.command.UpdateContinentCommand;
import com.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zooapp.continent.application.query.GetContinentQuery;
import com.zooapp.continent.application.query.ListContinentsQuery;
import com.zooapp.continent.domain.exception.ContinentNotFoundException;
import com.zooapp.continent.domain.exception.DuplicateContinentNameException;
import com.zooapp.continent.domain.model.Continent;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ContinentServiceTest {

    static class FakePort implements ContinentRepositoryPort {
        final Map<UUID, Continent> store = new LinkedHashMap<>();

        public Continent save(Continent c) {
            UUID id = c.getId() != null ? c.getId() : UUID.randomUUID();
            Continent saved = Continent.restore(id, c.getContinentName(), Instant.now(), Instant.now(), c.getDeletedAt());
            store.put(id, saved);
            return saved;
        }

        public Optional<Continent> findActiveById(UUID id) {
            return Optional.ofNullable(store.get(id)).filter(c -> !c.isDeleted());
        }

        public List<Continent> findAllActiveOrderByName() {
            return store.values().stream().filter(c -> !c.isDeleted())
                    .sorted(Comparator.comparing(Continent::getName)).toList();
        }

        public boolean existsActiveByNameIgnoreCase(String name, UUID excludeId) {
            return store.values().stream().anyMatch(c -> !c.isDeleted()
                    && c.getName().equalsIgnoreCase(name) && !c.getId().equals(excludeId));
        }
    }

    FakePort port;
    ContinentService service;

    @BeforeEach
    void setUp() {
        port = new FakePort();
        service = new ContinentService(port);
    }

    @Test
    void createAndGet() {
        Continent c = service.execute(new CreateContinentCommand(" Africa "));
        assertEquals("Africa", c.getName());
        assertEquals(c.getId(), service.execute(new GetContinentQuery(c.getId())).getId());
    }

    @Test
    void duplicateRejectedIgnoringCaseAndSpaces() {
        service.execute(new CreateContinentCommand("Africa"));
        assertThrows(DuplicateContinentNameException.class,
                () -> service.execute(new CreateContinentCommand(" africa ")));
    }

    @Test
    void getUnknownNotFound() {
        assertThrows(ContinentNotFoundException.class, () -> service.execute(new GetContinentQuery(UUID.randomUUID())));
    }

    @Test
    void listSortedByName() {
        service.execute(new CreateContinentCommand("Europe"));
        service.execute(new CreateContinentCommand("Asia"));
        assertEquals(List.of("Asia", "Europe"),
                service.execute(new ListContinentsQuery()).stream().map(Continent::getName).toList());
    }

    @Test
    void updateRenamesAndRejectsDuplicate() {
        Continent a = service.execute(new CreateContinentCommand("Afrika"));
        service.execute(new CreateContinentCommand("Asia"));
        assertEquals("Africa", service.execute(new UpdateContinentCommand(a.getId(), "Africa")).getName());
        assertThrows(DuplicateContinentNameException.class,
                () -> service.execute(new UpdateContinentCommand(a.getId(), "ASIA")));
        assertEquals("AFRICA", service.execute(new UpdateContinentCommand(a.getId(), "AFRICA")).getName());
        assertThrows(ContinentNotFoundException.class,
                () -> service.execute(new UpdateContinentCommand(UUID.randomUUID(), "X")));
    }

    @Test
    void deleteSoftAndNameReusable() {
        Continent a = service.execute(new CreateContinentCommand("Africa"));
        service.execute(new DeleteContinentCommand(a.getId()));
        assertThrows(ContinentNotFoundException.class, () -> service.execute(new GetContinentQuery(a.getId())));
        assertThrows(ContinentNotFoundException.class, () -> service.execute(new DeleteContinentCommand(a.getId())));
        assertDoesNotThrow(() -> service.execute(new CreateContinentCommand("Africa")));
    }
}
