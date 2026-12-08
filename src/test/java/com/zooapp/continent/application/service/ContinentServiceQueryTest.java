package com.zooapp.continent.application.service;

import static org.junit.jupiter.api.Assertions.*;

import com.zooapp.continent.application.query.*;
import com.zooapp.continent.domain.exception.ContinentNotFoundException;
import com.zooapp.continent.domain.model.Continent;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ContinentServiceQueryTest {

    private final FakeContinentRepositoryPort repo = new FakeContinentRepositoryPort();
    private final ContinentService service = new ContinentService(repo);

    @Test
    void listIsEmptyWhenNone() {
        assertTrue(service.list(new ListContinentsQuery()).isEmpty());
    }

    @Test
    void listIsAlphabetical() {
        repo.save(Continent.create("europe"));
        repo.save(Continent.create("Asia"));
        repo.save(Continent.create("Africa"));
        var names = service.list(new ListContinentsQuery()).stream().map(Continent::name).toList();
        assertEquals(java.util.List.of("Africa", "Asia", "europe"), names);
    }

    @Test
    void getReturnsOrThrows() {
        Continent c = repo.save(Continent.create("Asia"));
        assertEquals("Asia", service.get(new GetContinentQuery(c.id())).name());
        assertThrows(ContinentNotFoundException.class,
                () -> service.get(new GetContinentQuery(UUID.randomUUID())));
    }
}
