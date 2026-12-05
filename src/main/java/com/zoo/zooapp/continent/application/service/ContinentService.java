package com.zoo.zooapp.continent.application.service;

import com.zoo.zooapp.continent.application.command.CreateContinentCommand;
import com.zoo.zooapp.continent.application.command.DeleteContinentCommand;
import com.zoo.zooapp.continent.application.command.UpdateContinentCommand;
import com.zoo.zooapp.continent.application.port.in.CreateContinentUseCase;
import com.zoo.zooapp.continent.application.port.in.DeleteContinentUseCase;
import com.zoo.zooapp.continent.application.port.in.GetContinentUseCase;
import com.zoo.zooapp.continent.application.port.in.ListContinentsUseCase;
import com.zoo.zooapp.continent.application.port.in.UpdateContinentUseCase;
import com.zoo.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zoo.zooapp.continent.application.query.GetContinentQuery;
import com.zoo.zooapp.continent.application.query.ListContinentsQuery;
import com.zoo.zooapp.continent.domain.exception.ContinentNotFoundException;
import com.zoo.zooapp.continent.domain.exception.DuplicateContinentException;
import com.zoo.zooapp.continent.domain.model.Continent;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContinentService implements CreateContinentUseCase, GetContinentUseCase,
        ListContinentsUseCase, UpdateContinentUseCase, DeleteContinentUseCase {

    private final ContinentRepositoryPort repository;

    public ContinentService(ContinentRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Continent create(CreateContinentCommand command) {
        Continent continent = Continent.create(command.name());
        if (repository.existsByNameIgnoreCase(continent.getName(), null)) {
            throw new DuplicateContinentException(continent.getName());
        }
        return repository.save(continent);
    }

    @Override
    @Transactional(readOnly = true)
    public Continent get(GetContinentQuery query) {
        return findOrThrow(query.id());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Continent> list(ListContinentsQuery query) {
        return repository.findAll();
    }

    @Override
    @Transactional
    public Continent update(UpdateContinentCommand command) {
        Continent continent = findOrThrow(command.id());
        continent.rename(command.name());
        if (repository.existsByNameIgnoreCase(continent.getName(), continent.getId())) {
            throw new DuplicateContinentException(continent.getName());
        }
        return repository.save(continent);
    }

    @Override
    @Transactional
    public void delete(DeleteContinentCommand command) {
        UUID id = command.id();
        findOrThrow(id);
        repository.deleteById(id);
    }

    private Continent findOrThrow(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ContinentNotFoundException(id));
    }
}
