package com.zooapp.continent.infrastructure.adapter.out.persistence.mapper;

import com.zooapp.continent.domain.model.Continent;
import com.zooapp.continent.domain.valueobject.ContinentName;
import com.zooapp.continent.infrastructure.adapter.out.persistence.entity.ContinentEntity;
import org.springframework.stereotype.Component;

@Component
public class ContinentPersistenceMapper {

    public Continent toDomain(ContinentEntity e) {
        return Continent.restore(
                e.getId(),
                ContinentName.of(e.getName()),
                e.getCreatedAt(),
                e.getUpdatedAt(),
                e.getDeletedAt()
        );
    }

    public ContinentEntity toEntity(Continent c) {
        ContinentEntity e = new ContinentEntity();
        e.setId(c.getId());
        e.setName(c.getName());
        e.setCreatedAt(c.getCreatedAt());
        e.setUpdatedAt(c.getUpdatedAt());
        e.setDeletedAt(c.getDeletedAt());
        return e;
    }
}
