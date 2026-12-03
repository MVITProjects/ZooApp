package com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.mapper;

import com.zoo.zooapp.continent.domain.model.Continent;
import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.entity.ContinentJpaEntity;

public class ContinentPersistenceMapper {

    public ContinentJpaEntity toEntity(Continent continent) {
        return new ContinentJpaEntity(continent.getId(), continent.getName());
    }

    public Continent toDomain(ContinentJpaEntity entity) {
        return Continent.reconstitute(entity.getId(), entity.getName());
    }
}
