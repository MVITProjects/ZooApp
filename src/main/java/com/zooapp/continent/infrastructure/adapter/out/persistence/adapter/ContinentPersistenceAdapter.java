package com.zooapp.continent.infrastructure.adapter.out.persistence.adapter;

import com.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zooapp.continent.domain.exception.ContinentInUseException;
import com.zooapp.continent.domain.exception.DuplicateContinentNameException;
import com.zooapp.continent.domain.model.Continent;
import com.zooapp.continent.infrastructure.adapter.out.persistence.entity.ContinentEntity;
import com.zooapp.continent.infrastructure.adapter.out.persistence.mapper.ContinentPersistenceMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ContinentPersistenceAdapter implements ContinentRepositoryPort {

    private final ContinentJpaRepository jpa;
    private final ContinentPersistenceMapper mapper;

    @Override
    public Continent save(Continent continent) {
        ContinentEntity entity = jpa.findById(continent.id()).orElseGet(ContinentEntity::new);
        mapper.applyTo(entity, continent);
        try {
            return mapper.toDomain(jpa.saveAndFlush(entity));
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateContinentNameException(continent.name());
        }
    }

    @Override
    public Optional<Continent> findById(UUID id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Continent> findAllOrderedByName() {
        return jpa.findAllByOrderByNameAsc().stream()
                .sorted(java.util.Comparator.comparing(c -> c.getName().toLowerCase()))
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByNameIgnoreCase(String name, UUID excludeId) {
        return excludeId == null
                ? jpa.existsByNameIgnoreCase(name)
                : jpa.existsByNameIgnoreCaseAndIdNot(name, excludeId);
    }

    @Override
    public void deleteById(UUID id) {
        try {
            jpa.deleteById(id);
            jpa.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ContinentInUseException(id);
        }
    }
}
