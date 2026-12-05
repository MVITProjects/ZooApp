package com.zoo.zooapp.continent.application.port.out;

import com.zoo.zooapp.continent.domain.model.Continent;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContinentRepositoryPort {

    Continent save(Continent continent);

    Optional<Continent> findById(UUID id);

    List<Continent> findAll();

    /** Case-insensitive name check; {@code excludedId} (nullable) is ignored. */
    boolean existsByNameIgnoreCase(String name, UUID excludedId);

    /**
     * Deletes the continent.
     *
     * @throws com.zoo.zooapp.continent.domain.exception.ContinentHasCountriesException
     *         when countries still reference it
     */
    void deleteById(UUID id);
}
