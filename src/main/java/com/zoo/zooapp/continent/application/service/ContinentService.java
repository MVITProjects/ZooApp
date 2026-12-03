package com.zoo.zooapp.continent.application.service;

import com.zoo.zooapp.continent.application.port.in.CreateContinentUseCase;
import com.zoo.zooapp.continent.application.port.in.DeleteContinentUseCase;
import com.zoo.zooapp.continent.application.port.in.GetContinentByIdUseCase;
import com.zoo.zooapp.continent.application.port.in.ListContinentsUseCase;
import com.zoo.zooapp.continent.application.port.in.UpdateContinentUseCase;
import com.zoo.zooapp.continent.application.port.in.commands.CreateContinentCommand;
import com.zoo.zooapp.continent.application.port.in.commands.UpdateContinentCommand;
import com.zoo.zooapp.continent.application.port.in.queries.GetContinentByIdQuery;
import com.zoo.zooapp.continent.application.port.in.queries.ListContinentsQuery;
import com.zoo.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zoo.zooapp.continent.domain.exception.ContinentAlreadyExistsException;
import com.zoo.zooapp.continent.domain.exception.ContinentNotFoundException;
import com.zoo.zooapp.continent.domain.model.Continent;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ContinentService implements
        CreateContinentUseCase,
        GetContinentByIdUseCase,
        ListContinentsUseCase,
        UpdateContinentUseCase,
        DeleteContinentUseCase {

    private final ContinentRepositoryPort continentRepositoryPort;

    public ContinentService(ContinentRepositoryPort continentRepositoryPort) {
        this.continentRepositoryPort = Objects.requireNonNull(
                continentRepositoryPort, "continentRepositoryPort must not be null");
    }

    @Override
    public Continent create(CreateContinentCommand command) {
        Continent continent = Continent.create(command.name());
        if (continentRepositoryPort.existsByNameIgnoreCase(continent.getName())) {
            throw new ContinentAlreadyExistsException(continent.getName());
        }
        return continentRepositoryPort.save(continent);
    }

    @Override
    public Continent getById(GetContinentByIdQuery query) {
        Objects.requireNonNull(query, "query must not be null");
        return continentRepositoryPort.findById(query.id())
                .orElseThrow(() -> new ContinentNotFoundException(query.id()));
    }

    @Override
    public List<Continent> listAll(ListContinentsQuery query) {
        Objects.requireNonNull(query, "query must not be null");
        return continentRepositoryPort.findAll();
    }

    @Override
    public Continent update(UpdateContinentCommand command) {
        Continent existing = continentRepositoryPort.findById(command.id())
                .orElseThrow(() -> new ContinentNotFoundException(command.id()));

        Continent updated = existing.rename(command.name());

        continentRepositoryPort.findByNameIgnoreCase(updated.getName())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> {
                    throw new ContinentAlreadyExistsException(updated.getName());
                });

        return continentRepositoryPort.save(updated);
    }

    @Override
    public void delete(UUID id) {
        if (!continentRepositoryPort.existsById(id)) {
            throw new ContinentNotFoundException(id);
        }
        continentRepositoryPort.deleteById(id);
    }
}
