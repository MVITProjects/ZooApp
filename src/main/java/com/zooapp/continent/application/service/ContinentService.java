package com.zooapp.continent.application.service;

import com.zooapp.continent.application.command.*;
import com.zooapp.continent.application.port.in.*;
import com.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zooapp.continent.application.query.*;
import com.zooapp.continent.domain.exception.ContinentNotFoundException;
import com.zooapp.continent.domain.exception.DuplicateContinentNameException;
import com.zooapp.continent.domain.model.Continent;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContinentService implements CreateContinentUseCase, GetContinentUseCase,
        ListContinentsUseCase, UpdateContinentUseCase, DeleteContinentUseCase {

    private final ContinentRepositoryPort repository;

    @Override
    @Transactional
    public Continent create(CreateContinentCommand command) {
        Continent continent = Continent.create(command.name());
        if (repository.existsByNameIgnoreCase(continent.name(), null)) {
            throw new DuplicateContinentNameException(continent.name());
        }
        return repository.save(continent);
    }

    @Override
    @Transactional(readOnly = true)
    public Continent get(GetContinentQuery query) {
        return repository.findById(query.id())
                .orElseThrow(() -> new ContinentNotFoundException(query.id()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Continent> list(ListContinentsQuery query) {
        return repository.findAllOrderedByName();
    }

    @Override
    @Transactional
    public Continent update(UpdateContinentCommand command) {
        Continent existing = repository.findById(command.id())
                .orElseThrow(() -> new ContinentNotFoundException(command.id()));
        Continent renamed = existing.rename(command.name());
        if (repository.existsByNameIgnoreCase(renamed.name(), renamed.id())) {
            throw new DuplicateContinentNameException(renamed.name());
        }
        return repository.save(renamed);
    }

    @Override
    @Transactional
    public void delete(DeleteContinentCommand command) {
        if (repository.findById(command.id()).isEmpty()) {
            throw new ContinentNotFoundException(command.id());
        }
        repository.deleteById(command.id());
    }
}
