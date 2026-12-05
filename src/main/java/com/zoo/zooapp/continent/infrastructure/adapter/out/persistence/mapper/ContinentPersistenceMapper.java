package com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.mapper;

import com.zoo.zooapp.continent.domain.model.Continent;
import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.entity.ContinentEntity;
import org.springframework.stereotype.Component;

@Component
public class ContinentPersistenceMapper {

    public Continent toDomain(ContinentEntity entity) {
        return Continent.restore(entity.getId(), entity.getName());
    }

    public ContinentEntity toEntity(Continent continent) {
        ContinentEntity entity = new ContinentEntity();
        entity.setId(continent.getId());
        entity.setName(continent.getName());
        return entity;
    }
}
