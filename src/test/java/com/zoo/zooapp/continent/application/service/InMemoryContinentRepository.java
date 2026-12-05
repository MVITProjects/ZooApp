package com.zoo.zooapp.continent.application.service;

import com.zoo.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zoo.zooapp.continent.domain.exception.ContinentHasCountriesException;
import com.zoo.zooapp.continent.domain.model.Continent;
import java.util.*;

class InMemoryContinentRepository implements ContinentRepositoryPort {

    final Map<UUID, Continent> store = new LinkedHashMap<>();
    final Set<UUID> withCountries = new HashSet<>();

    @Override public Continent save(Continent c) { store.put(c.getId(), c); return c; }
    @Override public Optional<Continent> findById(UUID id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<Continent> findAll() { return new ArrayList<>(store.values()); }
    @Override public boolean existsByNameIgnoreCase(String name, UUID excludedId) {
        return store.values().stream().anyMatch(c -> !c.getId().equals(excludedId) && c.getName().equalsIgnoreCase(name));
    }
    @Override public void deleteById(UUID id) {
        if (withCountries.contains(id)) throw new ContinentHasCountriesException(id);
        store.remove(id);
    }
}
