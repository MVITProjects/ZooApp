package com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.adapter;

import com.zoo.zooapp.continent.domain.exception.ContinentHasCountriesException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import com.zoo.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zoo.zooapp.continent.domain.model.Continent;
import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.mapper.ContinentPersistenceMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class ContinentPersistenceAdapter implements ContinentRepositoryPort {

    private final ContinentJpaRepository continents;
    private final ContinentPersistenceMapper mapper;

    public ContinentPersistenceAdapter(ContinentJpaRepository continents,
                                       ContinentPersistenceMapper mapper) {
        this.continents = continents;
        this.mapper = mapper;
    }

    @Override
    public Continent save(Continent continent) {
        return mapper.toDomain(continents.saveAndFlush(mapper.toEntity(continent)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Continent> findById(UUID id) {
        return continents.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Continent> findAll() {
        return continents.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameIgnoreCase(String name, UUID excludedId) {
        return excludedId == null
                ? continents.existsByNameIgnoreCase(name)
                : continents.existsByNameIgnoreCaseAndIdNot(name, excludedId);
    }

    @Override
    public void deleteById(UUID id) {
        try {
            continents.deleteById(id);
            continents.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ContinentHasCountriesException(id);
        }
    }
}
