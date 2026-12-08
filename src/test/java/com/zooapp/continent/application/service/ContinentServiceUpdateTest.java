package com.zooapp.continent.application.service;

import static org.junit.jupiter.api.Assertions.*;

import com.zooapp.continent.application.command.*;
import com.zooapp.continent.domain.exception.*;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ContinentServiceUpdateTest {

    private final FakeContinentRepositoryPort repo = new FakeContinentRepositoryPort();
    private final ContinentService service = new ContinentService(repo);

    @Test
    void renames() {
        var c = service.create(new CreateContinentCommand("Asya"));
        assertEquals("Asia", service.update(new UpdateContinentCommand(c.id(), "Asia")).name());
    }

    @Test
    void sameNameOrCaseChangeAllowed() {
        var c = service.create(new CreateContinentCommand("Asia"));
        assertEquals("ASIA", service.update(new UpdateContinentCommand(c.id(), "ASIA")).name());
    }

    @Test
    void duplicateOfOtherRejected() {
        service.create(new CreateContinentCommand("Africa"));
        var c = service.create(new CreateContinentCommand("Asia"));
        assertThrows(DuplicateContinentNameException.class,
                () -> service.update(new UpdateContinentCommand(c.id(), "africa")));
    }

    @Test
    void notFoundAndInvalid() {
        assertThrows(ContinentNotFoundException.class,
                () -> service.update(new UpdateContinentCommand(UUID.randomUUID(), "X")));
        var c = service.create(new CreateContinentCommand("Asia"));
        assertThrows(InvalidContinentException.class,
                () -> service.update(new UpdateContinentCommand(c.id(), " ")));
    }
}
