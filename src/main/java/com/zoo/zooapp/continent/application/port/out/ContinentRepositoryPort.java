package com.zoo.zooapp.continent.application.port.out;

import com.zoo.zooapp.continent.domain.model.Continent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContinentRepositoryPort {

    Continent save(Continent continent);

    Optional<Continent> findById(UUID id);

    List<Continent> findAll();

    boolean existsByNameIgnoreCase(String name);

    Optional<Continent> findByNameIgnoreCase(String name);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
