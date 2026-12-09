package com.zooapp.continent.application.port.out;

import com.zooapp.continent.domain.model.Continent;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContinentRepositoryPort {

    Continent save(Continent continent);

    Optional<Continent> findActiveById(UUID id);

    List<Continent> findAllActiveOrderByName();

    /** True if an active continent with this name (ignoring case) exists, other than {@code excludeId} (may be null). */
    boolean existsActiveByNameIgnoreCase(String name, UUID excludeId);
}
