package com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.adapter;

import com.zoo.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zoo.zooapp.continent.domain.model.Continent;
import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.entity.ContinentJpaEntity;
import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.mapper.ContinentPersistenceMapper;
import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.repository.SpringDataContinentRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class ContinentPersistenceAdapter implements ContinentRepositoryPort {

    private final SpringDataContinentRepository repository;
    private final ContinentPersistenceMapper mapper;

    public ContinentPersistenceAdapter(
            SpringDataContinentRepository repository,
            ContinentPersistenceMapper mapper) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
    }

    @Override
    public Continent save(Continent continent) {
        ContinentJpaEntity saved = repository.save(mapper.toEntity(continent));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Continent> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Continent> findAll() {
        return repository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        return repository.existsByNameIgnoreCase(name);
    }

    @Override
    public Optional<Continent> findByNameIgnoreCase(String name) {
        return repository.findByNameIgnoreCase(name).map(mapper::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return repository.existsById(id);
    }

    @Override
    public void deleteById(UUID id) {
        repository.deleteById(id);
    }
}
