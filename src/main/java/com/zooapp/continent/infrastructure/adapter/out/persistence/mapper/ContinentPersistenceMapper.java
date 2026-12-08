package com.zooapp.continent.infrastructure.adapter.out.persistence.mapper;

import com.zooapp.continent.domain.model.Continent;
import com.zooapp.continent.infrastructure.adapter.out.persistence.entity.ContinentEntity;
import org.springframework.stereotype.Component;

@Component
public class ContinentPersistenceMapper {

    public Continent toDomain(ContinentEntity e) {
        return Continent.restore(e.getId(), e.getName(), e.getCreatedAt(), e.getUpdatedAt());
    }

    /** Copies domain state onto an entity (new or already loaded); audit fields stay untouched. */
    public ContinentEntity applyTo(ContinentEntity e, Continent c) {
        e.setId(c.id());
        e.setName(c.name());
        return e;
    }
}
