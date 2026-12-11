package com.zooapp.continent.application.service;

import com.zooapp.continent.application.command.CreateContinentCommand;
import com.zooapp.continent.application.command.DeleteContinentCommand;
import com.zooapp.continent.application.command.UpdateContinentCommand;
import com.zooapp.continent.application.port.in.CreateContinentUseCase;
import com.zooapp.continent.application.port.in.DeleteContinentUseCase;
import com.zooapp.continent.application.port.in.GetContinentUseCase;
import com.zooapp.continent.application.port.in.ListContinentsUseCase;
import com.zooapp.continent.application.port.in.UpdateContinentUseCase;
import com.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zooapp.continent.application.query.GetContinentQuery;
import com.zooapp.continent.application.query.ListContinentsQuery;
import com.zooapp.continent.domain.exception.ContinentNotFoundException;
import com.zooapp.continent.domain.exception.DuplicateContinentNameException;
import com.zooapp.continent.domain.model.Continent;
import com.zooapp.continent.domain.valueobject.ContinentName;
import java.util.List;
import java.util.UUID;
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
    public Continent execute(CreateContinentCommand command) {
        Continent continent = Continent.create(ContinentName.of(command.name()));
        ensureNameFree(continent.getName(), null);
        return repository.save(continent);
    }

    @Override
    @Transactional(readOnly = true)
    public Continent execute(GetContinentQuery query) {
        return find(query.id());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Continent> execute(ListContinentsQuery query) {
        return repository.findAllActiveOrderByName();
    }

    @Override
    @Transactional
    public Continent execute(UpdateContinentCommand command) {
        Continent continent = find(command.id());
        continent.rename(ContinentName.of(command.name()));
        ensureNameFree(continent.getName(), continent.getId());
        return repository.save(continent);
    }

    @Override
    @Transactional
    public void execute(DeleteContinentCommand command) {
        Continent continent = find(command.id());
        continent.markDeleted();
        repository.save(continent);
    }

    private Continent find(UUID id) {
        return repository.findActiveById(id)
                .orElseThrow(() -> new ContinentNotFoundException("Continent not found: " + id));
    }

    private void ensureNameFree(String name, UUID excludeId) {
        if (repository.existsActiveByNameIgnoreCase(name, excludeId)) {
            throw new DuplicateContinentNameException("Continent name already exists: " + name);
        }
    }
}
