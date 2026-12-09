package com.zooapp.continent.infrastructure.adapter.out.persistence.adapter;

import com.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zooapp.continent.domain.exception.ContinentInUseException;
import com.zooapp.continent.domain.exception.DuplicateContinentNameException;
import com.zooapp.continent.domain.model.Continent;
import com.zooapp.continent.infrastructure.adapter.out.persistence.mapper.ContinentPersistenceMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
public class ContinentPersistenceAdapter implements ContinentRepositoryPort {

    private final ContinentJpaRepository repository;
    private final ContinentPersistenceMapper mapper;

    @Override
    @Transactional
    public Continent save(Continent continent) {
        try {
            return mapper.toDomain(repository.saveAndFlush(mapper.toEntity(continent)));
        } catch (DataIntegrityViolationException ex) {
            String msg = String.valueOf(ex.getMostSpecificCause().getMessage()).toLowerCase();
            if (msg.contains("foreign key") || msg.contains("fk_")) {
                throw new ContinentInUseException("Continent is still referenced by other records");
            }
            throw new DuplicateContinentNameException("Continent name already exists");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Continent> findActiveById(UUID id) {
        return repository.findByIdAndDeletedAtIsNull(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Continent> findAllActiveOrderByName() {
        return repository.findAllByDeletedAtIsNullOrderByNameAsc().stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsActiveByNameIgnoreCase(String name, UUID excludeId) {
        return excludeId == null
                ? repository.existsByNameIgnoreCaseAndDeletedAtIsNull(name)
                : repository.existsByNameIgnoreCaseAndDeletedAtIsNullAndIdNot(name, excludeId);
    }
}
