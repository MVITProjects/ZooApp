package com.zooapp.continent.application.service;

import static org.junit.jupiter.api.Assertions.*;

import com.zooapp.continent.application.command.*;
import com.zooapp.continent.domain.exception.*;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ContinentServiceDeleteTest {

    private final FakeContinentRepositoryPort repo = new FakeContinentRepositoryPort();
    private final ContinentService service = new ContinentService(repo);

    @Test
    void deletes() {
        var c = service.create(new CreateContinentCommand("Asia"));
        service.delete(new DeleteContinentCommand(c.id()));
        assertTrue(repo.store.isEmpty());
    }

    @Test
    void notFound() {
        assertThrows(ContinentNotFoundException.class,
                () -> service.delete(new DeleteContinentCommand(UUID.randomUUID())));
    }

    @Test
    void inUsePropagates() {
        var c = service.create(new CreateContinentCommand("Asia"));
        repo.inUse.add(c.id());
        assertThrows(ContinentInUseException.class, () -> service.delete(new DeleteContinentCommand(c.id())));
        assertEquals(1, repo.store.size());
    }
}
