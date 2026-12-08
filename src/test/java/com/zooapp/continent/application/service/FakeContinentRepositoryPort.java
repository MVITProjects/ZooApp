package com.zooapp.continent.application.service;

import com.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zooapp.continent.domain.exception.ContinentInUseException;
import com.zooapp.continent.domain.model.Continent;
import java.util.*;

class FakeContinentRepositoryPort implements ContinentRepositoryPort {

    final Map<UUID, Continent> store = new LinkedHashMap<>();
    final Set<UUID> inUse = new HashSet<>();

    @Override public Continent save(Continent c) { store.put(c.id(), c); return c; }
    @Override public Optional<Continent> findById(UUID id) { return Optional.ofNullable(store.get(id)); }

    @Override
    public List<Continent> findAllOrderedByName() {
        return store.values().stream()
                .sorted(Comparator.comparing(c -> c.name().toLowerCase())).toList();
    }

    @Override
    public boolean existsByNameIgnoreCase(String name, UUID excludeId) {
        return store.values().stream()
                .anyMatch(c -> c.name().equalsIgnoreCase(name) && !c.id().equals(excludeId));
    }

    @Override
    public void deleteById(UUID id) {
        if (inUse.contains(id)) throw new ContinentInUseException(id);
        store.remove(id);
    }
}
