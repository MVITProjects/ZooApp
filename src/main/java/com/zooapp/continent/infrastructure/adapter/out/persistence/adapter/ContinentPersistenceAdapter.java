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
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@Slf4j
public class ContinentPersistenceAdapter implements ContinentRepositoryPort {

    private final ContinentJpaRepository repository;
    private final ContinentPersistenceMapper mapper;

    @Override
    @Transactional
    public Continent save(Continent continent) {
        try {
            log.info("Calling ContinentJpaRepository.saveAndFlush: id={}", continent.getId());
            Continent saved = mapper.toDomain(repository.saveAndFlush(mapper.toEntity(continent)));
            log.info("ContinentJpaRepository.saveAndFlush completed: id={}", saved.getId());
            return saved;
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
        log.info("Calling ContinentJpaRepository.findByIdAndDeletedAtIsNull: id={}", id);
        Optional<Continent> found = repository.findByIdAndDeletedAtIsNull(id).map(mapper::toDomain);
        log.info("ContinentJpaRepository.findByIdAndDeletedAtIsNull completed: found={}", found.isPresent());
        return found;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Continent> findAllActiveOrderByName() {
        log.info("Calling ContinentJpaRepository.findAllByDeletedAtIsNullOrderByNameAsc");
        List<Continent> all = repository.findAllByDeletedAtIsNullOrderByNameAsc().stream().map(mapper::toDomain).toList();
        log.info("ContinentJpaRepository.findAllByDeletedAtIsNullOrderByNameAsc completed: count={}", all.size());
        return all;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsActiveByNameIgnoreCase(String name, UUID excludeId) {
        log.info("Calling ContinentJpaRepository.existsByNameIgnoreCase: name={}, excludeId={}", name, excludeId);
        boolean exists = excludeId == null
                ? repository.existsByNameIgnoreCaseAndDeletedAtIsNull(name)
                : repository.existsByNameIgnoreCaseAndDeletedAtIsNullAndIdNot(name, excludeId);
        log.info("ContinentJpaRepository.existsByNameIgnoreCase completed: exists={}", exists);
        return exists;
    }
}
