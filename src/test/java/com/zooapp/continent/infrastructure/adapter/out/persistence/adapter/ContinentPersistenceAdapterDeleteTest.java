package com.zooapp.continent.infrastructure.adapter.out.persistence.adapter;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.zooapp.continent.domain.exception.ContinentInUseException;
import com.zooapp.continent.infrastructure.adapter.out.persistence.mapper.ContinentPersistenceMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

/** Simulates the FK violation raised when countries reference the continent (countries not mapped yet). */
class ContinentPersistenceAdapterDeleteTest {

    @Test
    void fkViolationMapsToInUse() {
        ContinentJpaRepository jpa = mock(ContinentJpaRepository.class);
        UUID id = UUID.randomUUID();
        doThrow(new DataIntegrityViolationException("fk")).when(jpa).flush();
        var adapter = new ContinentPersistenceAdapter(jpa, new ContinentPersistenceMapper());
        assertThrows(ContinentInUseException.class, () -> adapter.deleteById(id));
        verify(jpa).deleteById(id);
    }
}
