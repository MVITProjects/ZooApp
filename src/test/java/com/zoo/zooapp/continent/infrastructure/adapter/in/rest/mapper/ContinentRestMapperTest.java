package com.zoo.zooapp.continent.infrastructure.adapter.in.rest.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto.ContinentRequest;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ContinentRestMapperTest {

    final ContinentRestMapper mapper = new ContinentRestMapper();
    final UUID id = UUID.randomUUID();

    @Test
    void mapsRequestToCommands() {
        ContinentRequest request = new ContinentRequest("Africa");
        assertEquals("Africa", mapper.toCreateCommand(request).name());
        assertEquals(id, mapper.toUpdateCommand(id, request).id());
        assertEquals("Africa", mapper.toUpdateCommand(id, request).name());
        assertEquals(id, mapper.toDeleteCommand(id).id());
    }

    @Test
    void mapsIdToGetQuery() {
        assertEquals(id, mapper.toGetQuery(id).id());
    }
}
