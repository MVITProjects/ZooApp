package com.zooapp.continent.application.port.out;

import com.zooapp.continent.domain.model.Continent;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContinentRepositoryPort {
    Continent save(Continent continent);
    Optional<Continent> findById(UUID id);
    List<Continent> findAllOrderedByName();
    /** True if another continent (id different from excludeId, may be null) has this name ignoring case. */
    boolean existsByNameIgnoreCase(String name, UUID excludeId);
    void deleteById(UUID id);
}
