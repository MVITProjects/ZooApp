package com.zooapp.continent.application.service;

import static org.junit.jupiter.api.Assertions.*;

import com.zooapp.continent.application.command.CreateContinentCommand;
import com.zooapp.continent.domain.exception.*;
import org.junit.jupiter.api.Test;

class ContinentServiceCreateTest {

    private final FakeContinentRepositoryPort repo = new FakeContinentRepositoryPort();
    private final ContinentService service = new ContinentService(repo);

    @Test
    void createsAndTrims() {
        var c = service.create(new CreateContinentCommand(" Africa "));
        assertEquals("Africa", c.name());
        assertEquals(1, repo.store.size());
    }

    @Test
    void rejectsDuplicateIgnoringCase() {
        service.create(new CreateContinentCommand("Africa"));
        assertThrows(DuplicateContinentNameException.class,
                () -> service.create(new CreateContinentCommand("AFRICA")));
    }

    @Test
    void rejectsInvalid() {
        assertThrows(InvalidContinentException.class, () -> service.create(new CreateContinentCommand("")));
        assertThrows(InvalidContinentException.class,
                () -> service.create(new CreateContinentCommand("x".repeat(21))));
    }
}
